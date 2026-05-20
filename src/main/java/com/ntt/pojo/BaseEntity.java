package com.ntt.pojo;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "active")
    private Boolean active;

    @Column(name = "created_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdDate;

    @Column(name = "updated_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedDate;

	@PrePersist
	protected void onCreate() {
		Date now = new Date();
		if (this.createdDate == null) {
			this.createdDate = now;
		}
		if (this.updatedDate == null) {
			this.updatedDate = now;
		}
		if (this.active == null) {
			this.active = true;
		}
	}

	@PreUpdate
	protected void onUpdate() {
		this.updatedDate = new Date();
	}
}
