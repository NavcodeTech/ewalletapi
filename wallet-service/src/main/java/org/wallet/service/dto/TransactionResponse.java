package org.wallet.service.dto;

public class TransactionResponse {
	
	 private Long transactionId;

	    private String status;

	    public TransactionResponse(Long transactionId, String status, String message) {
			super();
			this.transactionId = transactionId;
			this.status = status;
			this.message = message;
		}

		private String message;

		public Long getTransactionId() {
			return transactionId;
		}

		public void setTransactionId(Long transactionId) {
			this.transactionId = transactionId;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public String getMessage() {
			return message;
		}

		public void setMessage(String message) {
			this.message = message;
		}
}
