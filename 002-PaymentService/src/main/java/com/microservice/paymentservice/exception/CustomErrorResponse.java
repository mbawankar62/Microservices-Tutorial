package com.microservice.paymentservice.exception;

import org.springframework.http.HttpStatus;

public class CustomErrorResponse {

	private HttpStatus status;
	private String errorMessage;
	private String errorCode;

	// Constructors
	public CustomErrorResponse() {
	}

	public CustomErrorResponse(HttpStatus status, String errorCode, String errorMessage) {
		this.status = status;
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}

	// Getters and Setters
	public HttpStatus getStatus() {
		return status;
	}

	public void setStatus(HttpStatus status) {
		this.status = status;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public static class Builder {
		private HttpStatus status;
		private String errorCode;
		private String errorMessage;

		public Builder status(HttpStatus status) {
			this.status = status;
			return this;
		}

		public Builder errorCode(String errorCode) {
			this.errorCode = errorCode;
			return this;
		}

		public Builder errorMessage(String errorMessage) {
			this.errorMessage = errorMessage;
			return this;
		}

		public CustomErrorResponse build() {
			CustomErrorResponse response = new CustomErrorResponse();
			response.status = this.status;
			response.errorCode = this.errorCode;
			response.errorMessage = this.errorMessage;
			return response;
		}
	}

	public static Builder builder() {
		return new Builder();
	}

}
