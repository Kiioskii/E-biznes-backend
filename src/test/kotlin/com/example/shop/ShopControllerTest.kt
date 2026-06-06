package com.example.shop

import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestMethodOrder
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(ShopController::class)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class ShopControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    @Order(1)
    fun `getProducts returns seeded products sorted by id`() {
        mockMvc.get("/api/products")
            .andExpect { status().isOk }
            .andExpect { jsonPath("$.length()").value(8) }
            .andExpect { jsonPath("$[0].id").value(1) }
            .andExpect { jsonPath("$[0].name").value("Laptop") }
    }

    @Test
    @Order(2)
    fun `getProduct returns product when it exists`() {
        mockMvc.get("/api/products/1")
            .andExpect { status().isOk }
            .andExpect { jsonPath("$.id").value(1) }
            .andExpect { jsonPath("$.name").value("Laptop") }
    }

    @Test
    @Order(3)
    fun `getProduct returns 404 when product does not exist`() {
        mockMvc.get("/api/products/99999")
            .andExpect { status().isNotFound }
    }

    @Test
    @Order(4)
    fun `saveCart returns total item count`() {
        mockMvc.post("/api/cart") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "items": [
                        {"productId": 1, "quantity": 2},
                        {"productId": 2, "quantity": 3}
                    ]
                }
            """.trimIndent()
        }
            .andExpect { status().isOk }
            .andExpect { jsonPath("$.message").value("Koszyk zapisany. Liczba sztuk: 5") }
    }

    @Test
    @Order(5)
    fun `processPayment returns confirmation message`() {
        mockMvc.post("/api/payments") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "fullName": "Jan Kowalski",
                    "email": "jan@example.com",
                    "address": "ul. Testowa 1",
                    "amount": 199.99
                }
            """.trimIndent()
        }
            .andExpect { status().isOk }
            .andExpect {
                jsonPath("$.message")
                    .value("Platnosc przyjeta od Jan Kowalski na kwote 199.99 PLN. Potwierdzenie wyslane na jan@example.com.")
            }
    }

    @Test
    @Order(6)
    fun `createProduct adds new product`() {
        mockMvc.post("/api/products") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "name": "Tablet",
                    "description": "Lekki tablet 10 cali",
                    "price": 899.00
                }
            """.trimIndent()
        }
            .andExpect { status().isCreated }
            .andExpect { jsonPath("$.id").value(9) }
            .andExpect { jsonPath("$.name").value("Tablet") }
    }

    @Test
    @Order(7)
    fun `updateProduct modifies existing product`() {
        mockMvc.put("/api/products/1") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "name": "Laptop Pro",
                    "description": "Zaktualizowany opis",
                    "price": 4299.99
                }
            """.trimIndent()
        }
            .andExpect { status().isOk }
            .andExpect { jsonPath("$.id").value(1) }
            .andExpect { jsonPath("$.name").value("Laptop Pro") }
            .andExpect { jsonPath("$.price").value(4299.99) }
    }

    @Test
    @Order(8)
    fun `updateProduct returns 404 when product does not exist`() {
        mockMvc.put("/api/products/99999") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "name": "Brak",
                    "description": "Brak",
                    "price": 1.00
                }
            """.trimIndent()
        }
            .andExpect { status().isNotFound }
    }

    @Test
    @Order(9)
    fun `deleteProduct removes existing product`() {
        mockMvc.delete("/api/products/9")
            .andExpect { status().isNoContent }
    }

    @Test
    @Order(10)
    fun `deleteProduct returns 404 when product does not exist`() {
        mockMvc.delete("/api/products/99999")
            .andExpect { status().isNotFound }
    }
}
