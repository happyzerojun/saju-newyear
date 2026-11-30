package com.saju.order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:flow;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1",
        "saju.purge-cron=-"
})
@AutoConfigureMockMvc
class OrderFlowTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired OrderRepository orders;
    @Autowired PaymentRepository payments;
    @Autowired ReportRepository reports;
    @Autowired PurgeJob purgeJob;

    @BeforeEach
    void clean() {
        reports.deleteAll();
        payments.deleteAll();
        orders.deleteAll();
    }

    record Created(String orderId, String token, int amount) {}

    private Created createOrder() throws Exception {
        MvcResult r = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"birthDate\":\"1972-08-15\",\"birthTime\":\"07:30\",\"consentPrivacy\":true}"))
                .andExpect(status().isCreated()).andReturn();
        JsonNode n = mapper.readTree(r.getResponse().getContentAsString());
        return new Created(n.get("orderId").asText(), n.get("accessToken").asText(), n.get("amount").asInt());
    }

    private int confirm(Created c, String key, int amount) throws Exception {
        return mvc.perform(post("/api/orders/" + c.orderId() + "/payments/confirm")
                        .header("X-Access-Token", c.token()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentKey\":\"" + key + "\",\"amount\":" + amount + "}"))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void 미리보기는_주문_없이_띠와_좋은_달_개수만_준다() throws Exception {
        mvc.perform(post("/api/preview").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"birthDate\":\"1972-08-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.animal").value("쥐"))
                .andExpect(jsonPath("$.yearPillar").value("정미"))
                .andExpect(jsonPath("$.months").doesNotExist());
        assertThat(orders.count()).isZero();
    }

    @Test
    void 동의하지_않으면_주문을_만들지_않는다() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"birthDate\":\"1972-08-15\",\"consentPrivacy\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CONSENT_REQUIRED"));
        assertThat(orders.count()).isZero();
    }

    @Test
    void 결제하면_12개월_리포트가_열린다_같은_키로_다시_승인해도_한_번만_결제된다() throws Exception {
        Created c = createOrder();
        mvc.perform(get("/api/reports/me").header("X-Access-Token", c.token()))
                .andExpect(status().isNotFound());

        assertThat(confirm(c, "mock_abc", c.amount())).isEqualTo(200);
        assertThat(confirm(c, "mock_abc", c.amount())).isEqualTo(200);
        assertThat(payments.count()).isEqualTo(1);

        mvc.perform(get("/api/reports/me").header("X-Access-Token", c.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.months.length()").value(12))
                .andExpect(jsonPath("$.disclaimer").exists());
    }

    @Test
    void 금액을_바꿔_보내면_거절() throws Exception {
        Created c = createOrder();
        assertThat(confirm(c, "mock_abc", 100)).isEqualTo(400);
        assertThat(orders.findByPublicId(c.orderId()).orElseThrow().getStatus()).isEqualTo(OrderStatus.READY);
    }

    @Test
    void 다른_주문의_토큰으로는_결제도_열람도_못_한다() throws Exception {
        Created mine = createOrder();
        Created other = createOrder();
        int s = mvc.perform(post("/api/orders/" + mine.orderId() + "/payments/confirm")
                        .header("X-Access-Token", other.token()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentKey\":\"mock_x\",\"amount\":" + mine.amount() + "}"))
                .andReturn().getResponse().getStatus();
        assertThat(s).isEqualTo(404);
        mvc.perform(get("/api/reports/me").header("X-Access-Token", "wrong")).andExpect(status().isUnauthorized());
    }

    @Test
    void 승인이_거절되면_주문이_다시_결제_가능_상태로_돌아온다() throws Exception {
        Created c = createOrder();
        assertThat(confirm(c, "mock_fail_1", c.amount())).isEqualTo(402);
        assertThat(orders.findByPublicId(c.orderId()).orElseThrow().getStatus()).isEqualTo(OrderStatus.READY);
        assertThat(confirm(c, "mock_ok_2", c.amount())).isEqualTo(200);
    }

    @Test
    void 동시에_다른_키로_승인해도_결제는_하나만_남는다() throws Exception {
        Created c = createOrder();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Callable<Integer>> calls = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String key = "mock_race_" + i;
            calls.add(() -> confirm(c, key, c.amount()));
        }
        List<Integer> codes = new ArrayList<>();
        for (Future<Integer> f : pool.invokeAll(calls)) codes.add(f.get());
        pool.shutdown();

        assertThat(codes).filteredOn(code -> code == 200).hasSize(1);
        assertThat(codes).filteredOn(code -> code != 200).allMatch(code -> code == 409);
        assertThat(payments.count()).isEqualTo(1);
    }

    @Test
    void 삭제_요청하면_생년월일과_리포트가_지워지고_결제_기록은_남는다() throws Exception {
        Created c = createOrder();
        confirm(c, "mock_del", c.amount());
        mvc.perform(delete("/api/me").header("X-Access-Token", c.token())).andExpect(status().isNoContent());

        FortuneOrder o = orders.findByPublicId(c.orderId()).orElseThrow();
        assertThat(o.getBirthDate()).isNull();
        assertThat(reports.count()).isZero();
        assertThat(payments.count()).isEqualTo(1);
        mvc.perform(get("/api/reports/me").header("X-Access-Token", c.token())).andExpect(status().isGone());
    }

    @Test
    void 파기_배치는_보관_기간이_지난_것만_지운다() throws Exception {
        Created fresh = createOrder();
        confirm(fresh, "mock_fresh", fresh.amount());
        assertThat(purgeJob.run()).isZero();
        assertThat(orders.findByPublicId(fresh.orderId()).orElseThrow().getBirthDate()).isNotNull();
    }
}
