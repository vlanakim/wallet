package com.example.wallet.controller;

import com.example.wallet.dto.WalletRequest;
import com.example.wallet.dto.WalletResponse;
import com.example.wallet.model.WalletOperation;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class WalletControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID walletId;

    @Autowired
    private NamedParameterJdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
        String sql = """
            INSERT INTO wallet (id, balance, created_at, updated_at)
            VALUES (:id, :balance, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", walletId)
                .addValue("balance", BigDecimal.ZERO));
    }

    @Test
    void depositAndGetBalance() throws Exception {

        WalletRequest request = WalletRequest.builder()
                .walletId(walletId)
                .operationType(WalletOperation.DEPOSIT)
                .amount(BigDecimal.valueOf(1000))
                .build();

        String responseJson = mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        WalletResponse depositResponse = objectMapper.readValue(responseJson, WalletResponse.class);
        assertThat(depositResponse.getBalance()).isEqualByComparingTo("1000");

        String getResponseJson = mockMvc.perform(get("/api/v1/wallets/" + walletId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        WalletResponse getResponse = objectMapper.readValue(getResponseJson, WalletResponse.class);
        assertThat(getResponse.getBalance()).isEqualByComparingTo("1000");
    }

    @Test
    void withdrawInsufficientFundsShouldReturnError() throws Exception {
        WalletRequest request = WalletRequest.builder()
                .walletId(walletId)
                .operationType(WalletOperation.WITHDRAW)
                .amount(BigDecimal.valueOf(500))
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
