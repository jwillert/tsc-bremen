package de.tscbremen.dergeraet.core.database

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.ktor.server.config.*
import io.mockk.every
import io.mockk.mockk

class DatabaseConfigTest : DescribeSpec({

    describe("getDatabaseConfig") {
        it("reads all properties from ApplicationConfig") {
            val config = mockk<ApplicationConfig>()

            fun mock(key: String, value: String) {
                val prop = mockk<ApplicationConfigValue>()
                every { prop.getString() } returns value
                every { config.property(key) } returns prop
            }

            mock("database.url", "jdbc:postgresql://localhost:5432/tsc")
            mock("database.user", "user")
            mock("database.password", "secret")
            mock("database.driver", "org.postgresql.Driver")
            mock("database.maxPoolSize", "5")

            val result = config.getDatabaseConfig()

            result.url shouldBe "jdbc:postgresql://localhost:5432/tsc"
            result.user shouldBe "user"
            result.password shouldBe "secret"
            result.driver shouldBe "org.postgresql.Driver"
            result.maxPoolSize shouldBe 5
        }
    }
})
