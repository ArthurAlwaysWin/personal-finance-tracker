package com.finance.tracker.common;

import java.time.LocalDateTime;

public interface SoftDeletable {

    boolean isDeleted();

    void softDelete();

    void restore();
}
