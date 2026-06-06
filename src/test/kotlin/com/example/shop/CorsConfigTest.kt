package com.example.shop

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.options
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class CorsConfigTest {

    

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `allows cors preflight from frontend origin`() {
        mockMvc.options("/api/products") {
            header("Origin", "http://localhost:5173")
            header("Access-Control-Request-Method", "GET")
        }
            .andExpect { status().isOk }
            .andExpect { header().string("Access-Control-Allow-Origin", "http://localhost:5173") }
    }
}
