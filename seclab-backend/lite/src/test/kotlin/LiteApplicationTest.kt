package me.myot233.seclab.lite

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.multipart
import org.springframework.transaction.annotation.Transactional

@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:lite;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "seclab.jwt.secret=local-test-only",
])
@AutoConfigureMockMvc
class LiteApplicationTest @Autowired constructor(
    private val mvc: MockMvc,
    private val db: JdbcTemplate,
) {
    @Test
    fun userErrorsStayInUserModule() {
        mvc.get("/stu/profile").andExpect {
            status { isUnauthorized() }
            jsonPath("$.status") { value(401) }
        }
    }

    @Test
    @Transactional
    fun courseReadsAndErrorsUseTheSameDatabase() {
        db.execute("""CREATE TABLE course (id INT PRIMARY KEY, course_name VARCHAR(100),
            course_description VARCHAR(100), difficulty INT, image_url VARCHAR(100),
            instructor VARCHAR(100), created_by BIGINT, course_status INT, tags VARCHAR(100), type VARCHAR(100))""")
        db.update("INSERT INTO course(id,course_name,course_description) VALUES(1,'Demo','Example')")
        mvc.get("/course/overview-list").andExpect {
            status { isOk() }
            jsonPath("$.isSuccess") { value(1) }
            jsonPath("$.data[0].id") { value(1) }
        }
        mvc.get("/course/99").andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
        }
    }

    @Test
    fun imageRouteRejectsMissingFile() {
        mvc.multipart("/api/images/upload").andExpect { status { isBadRequest() } }
    }
}
