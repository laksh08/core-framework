package com.enterprise.samples.soap.service;

import com.enterprise.framework.core.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link AccountService}.
 */
class AccountServiceTest {

  private final AccountService accountService = new AccountService();

  @Test
  void returnsActiveAccount() {
    var response = accountService.lookup("A-100");
    assertThat(response.getStatus()).isEqualTo("ACTIVE");
  }

  @Test
  void rejectsUnknownAccount() {
    assertThatThrownBy(() -> accountService.lookup("UNKNOWN"))
        .isInstanceOf(BusinessException.class);
  }
}
