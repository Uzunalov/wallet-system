package com.uzunalov.wallet.app;

import com.uzunalov.wallet.app.dto.OpenWalletRequest;
import com.uzunalov.wallet.query.projection.WalletBalanceView;
import com.uzunalov.wallet.query.repository.WalletBalanceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class WalletIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private WalletBalanceRepository balanceRepository;

    @Test
    void shouldCreateWalletAndBeAbleToGetBalance() {
        // Given
        OpenWalletRequest request = new OpenWalletRequest("John Doe", new BigDecimal("50.00"), "USD");

        // When
        ResponseEntity<String> createResponse = restTemplate.postForEntity("/commands/wallets", request, String.class);

        // Then
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String walletId = createResponse.getBody();
        assertThat(walletId).isNotNull();

        // Check if balance exists in repository (Wait a bit for async if it were async, but here it is sync via Spring Events)
        Optional<WalletBalanceView> balanceView = balanceRepository.findById(java.util.UUID.fromString(walletId));
        
        // This is expected to FAIL before the fix
        assertThat(balanceView).isPresent();
        assertThat(balanceView.get().getBalance()).isEqualByComparingTo("50.00");

        // When
        ResponseEntity<WalletBalanceView> queryResponse = restTemplate.getForEntity("/queries/wallets/" + walletId + "/balance", WalletBalanceView.class);

        // Then
        assertThat(queryResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(queryResponse.getBody().getBalance()).isEqualByComparingTo("50.00");
    }
}
