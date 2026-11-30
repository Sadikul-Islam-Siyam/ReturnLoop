package com.returnloop.event;

import java.math.BigDecimal;

public record ContainerReturnedEvent(Long borrowId, Long buyerId, Long containerId,
                                     Long issuedPartnerId, Long returnPartnerId, boolean crossLocation,
                                     long daysLate, BigDecimal latePenalty) {
}
