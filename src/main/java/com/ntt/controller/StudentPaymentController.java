package com.ntt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.dto.response.ApiResponse;
import com.ntt.dto.response.CheckoutResponse;
import com.ntt.dto.response.PaymentStatusResponse;
import com.ntt.exception.UnauthorizedException;
import com.ntt.pojo.User;
import com.ntt.service.PaymentService;
import com.ntt.service.UserService;

@RestController
@RequestMapping("/api/v1/student")
public class StudentPaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserService userService;

    @PostMapping("/courses/{courseId}/checkout")
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkout(
            @PathVariable("courseId") Long courseId, @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        CheckoutResponse data = paymentService.checkout(student, courseId);
        return ResponseEntity.ok(ApiResponse.success("Tạo thanh toán MoMo thành công", data));
    }

    @GetMapping("/payments/{orderId}")
    public ResponseEntity<ApiResponse<PaymentStatusResponse>> paymentStatus(
            @PathVariable("orderId") String orderId, @AuthenticationPrincipal UserDetails principal) {
        User student = requireUser(principal);
        return ResponseEntity.ok(ApiResponse.success("OK", paymentService.getPaymentStatus(student, orderId)));
    }

    private User requireUser(UserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Chưa đăng nhập");
        }
        return userService.getUserByUsername(principal.getUsername());
    }
}
