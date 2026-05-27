package com.ntt.service.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntt.dto.response.CheckoutResponse;
import com.ntt.dto.response.PaymentStatusResponse;
import com.ntt.exception.DuplicateResourceException;
import com.ntt.exception.ForbiddenException;
import com.ntt.exception.InvalidRoleException;
import com.ntt.exception.ResourceNotFoundException;
import com.ntt.payment.PaymentStatus;
import com.ntt.pojo.Course;
import com.ntt.pojo.Transaction;
import com.ntt.pojo.TransactionDetail;
import com.ntt.pojo.User;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.ManageCourseRepository;
import com.ntt.repository.TransactionRepository;
import com.ntt.service.EnrollmentService;
import com.ntt.service.MomoPaymentService;
import com.ntt.service.PaymentService;
import com.ntt.service.impl.MomoPaymentServiceImpl.MomoCreateResult;
import com.ntt.service.impl.MomoPaymentServiceImpl.MomoQueryResult;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final long MIN_AMOUNT_VND = 1000L;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ManageCourseRepository manageCourseRepository;

    @Autowired
    private MomoPaymentService momoPaymentService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public CheckoutResponse checkout(User student, Long courseId) {
        requireStudent(student);

        Course course = courseRepository.findByIdWithDetails(courseId);
        if (course == null || !Boolean.TRUE.equals(course.getActive())) {
            throw new ResourceNotFoundException("Không tìm thấy khóa học hoặc khóa học không còn mở");
        }

        if (course.getInstructorId() != null && course.getInstructorId().getId().equals(student.getId())) {
            throw new ForbiddenException("Giảng viên không thể mua khóa học của chính mình");
        }

        if (manageCourseRepository
                .findActiveEnrollment(student.getId(), courseId, EnrollmentService.STATUS_ENROLLED)
                .isPresent()) {
            throw new DuplicateResourceException("Bạn đã đăng ký khóa học này");
        }

        long amount = toVndAmount(course.getPrice());
        if (amount <= 0) {
            throw new IllegalArgumentException("Khóa học miễn phí. Dùng POST /api/v1/student/courses/{id}/enroll");
        }

        UUID transactionId = UUID.randomUUID();
        String orderId = transactionId.toString();
        String requestId = UUID.randomUUID().toString();
        String orderInfo = "Thanh toan khoa hoc " + course.getId() + " - " + course.getSubject();
        String extraData = buildExtraData(student.getId(), courseId);

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setUserId(student);
        transaction.setOrderCode(orderId);
        transaction.setTotalAmount(BigDecimal.valueOf(amount));
        transaction.setCurrency(PaymentStatus.CURRENCY_VND);
        transaction.setStatus(PaymentStatus.PENDING);
        transaction.setProvider(PaymentStatus.PROVIDER_MOMO);
        transaction.setActive(true);
        transaction.setCreatedDate(new Date());
        transactionRepository.save(transaction);

        TransactionDetail detail = new TransactionDetail();
        detail.setTransactionId(transaction);
        detail.setCourseId(course);
        detail.setPriceAtPurchase(course.getPrice());
        detail.setActive(true);
        detail.setCreatedDate(new Date());
        transactionRepository.saveDetail(detail);

        MomoCreateResult momo = momoPaymentService.createPayment(orderId, requestId, amount, orderInfo, extraData);
        if (momo.payUrl() == null || momo.payUrl().isBlank()) {
            throw new IllegalStateException("MoMo không trả về payUrl");
        }

        return new CheckoutResponse(orderId, amount, momo.payUrl(), momo.deeplink());
    }

    @Override
    public void handleMomoIpn(Map<String, Object> payload) {
        Map<String, String> fields = flattenIpn(payload);
        String signature = fields.get("signature");
        if (!momoPaymentService.verifyIpnSignature(fields, signature)) {
            throw new IllegalArgumentException("Chữ ký IPN MoMo không hợp lệ");
        }

        String orderId = fields.get("orderId");
        Transaction transaction = transactionRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch: " + orderId));

        int resultCode = parseInt(fields.get("resultCode"), -1);
        if (resultCode != 0) {
            if (!isStatus(transaction, PaymentStatus.SUCCESS)) {
                transaction.setStatus(PaymentStatus.FAILED);
                transaction.setUpdatedDate(new Date());
                transactionRepository.update(transaction);
            }
            return;
        }

        if (isStatus(transaction, PaymentStatus.SUCCESS)) {
            return;
        }

        long paidAmount = parseLong(fields.get("amount"), -1);
        long expected = transaction.getTotalAmount().longValue();
        if (paidAmount != expected) {
            throw new IllegalArgumentException("Số tiền IPN không khớp đơn hàng");
        }

        transaction.setStatus(PaymentStatus.SUCCESS);
        transaction.setProviderTransactionId(fields.get("transId"));
        transaction.setUpdatedDate(new Date());
        transactionRepository.update(transaction);

        TransactionDetail detail = transactionRepository
                .findDetailByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết giao dịch"));

        Long courseId = detail.getCourseId() != null ? detail.getCourseId().getId() : null;
        if (courseId == null) {
            throw new IllegalStateException("Giao dịch thiếu courseId");
        }

        enrollmentService.enrollAfterPayment(transaction.getUserId(), courseId);
    }

    @Override
    public PaymentStatusResponse getPaymentStatus(User student, String orderId) {
        requireStudent(student);

        Transaction transaction = transactionRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch"));

        if (transaction.getUserId() == null
                || !transaction.getUserId().getId().equals(student.getId())) {
            throw new ForbiddenException("Bạn không có quyền xem giao dịch này");
        }

        if (isStatus(transaction, PaymentStatus.PENDING)) {
            String requestId = UUID.randomUUID().toString();
            MomoQueryResult query = momoPaymentService.queryPayment(orderId, requestId);
            if (query.resultCode() == 0) {
                transaction.setStatus(PaymentStatus.SUCCESS);
                transaction.setUpdatedDate(new Date());
                transactionRepository.update(transaction);

                TransactionDetail detail = transactionRepository.findDetailByOrderId(orderId).orElse(null);
                if (detail != null && detail.getCourseId() != null) {
                    enrollmentService.enrollAfterPayment(student, detail.getCourseId().getId());
                }
            }
        }

        short status = transaction.getStatus() == null ? PaymentStatus.PENDING : transaction.getStatus();
        TransactionDetail detail = transactionRepository.findDetailByOrderId(orderId).orElse(null);
        Long courseId = detail != null && detail.getCourseId() != null ? detail.getCourseId().getId() : null;

        boolean enrolled = courseId != null
                && manageCourseRepository
                        .findActiveEnrollment(student.getId(), courseId, EnrollmentService.STATUS_ENROLLED)
                        .isPresent();

        return new PaymentStatusResponse(
                orderId, status, PaymentStatus.labelFor(status), courseId, enrolled);
    }

    private long toVndAmount(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            return 0;
        }
        long amount = price.longValue();
        if (amount < MIN_AMOUNT_VND) {
            throw new IllegalArgumentException("Giá khóa học tối thiểu " + MIN_AMOUNT_VND + " VND để thanh toán MoMo");
        }
        return amount;
    }

    private String buildExtraData(Long userId, Long courseId) {
        try {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("userId", userId);
            data.put("courseId", courseId);
            String json = objectMapper.writeValueAsString(data);
            return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return "";
        }
    }

    private Map<String, String> flattenIpn(Map<String, Object> payload) {
        Map<String, String> fields = new LinkedHashMap<>();
        payload.forEach((key, value) -> {
            if (value != null) {
                fields.put(key, String.valueOf(value));
            }
        });
        return fields;
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static long parseLong(String value, long defaultValue) {
        try {
            return value == null ? defaultValue : Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void requireStudent(User user) {
        if (user == null) {
            throw new ForbiddenException("Không xác định được người dùng");
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            throw new InvalidRoleException("Chỉ sinh viên mới được thanh toán khóa học");
        }
    }

    private static boolean isStatus(Transaction transaction, short expected) {
        return transaction.getStatus() != null && transaction.getStatus() == expected;
    }
}
