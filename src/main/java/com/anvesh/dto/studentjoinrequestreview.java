package com.anvesh.dto;

import jakarta.validation.constraints.NotNull;

public class studentjoinrequestreview {
    @NotNull(message = "Approval decision is required")
    private Boolean approve;
    public Boolean getApprove() { return approve; }
    public void setApprove(Boolean approve) { this.approve = approve; }
}
