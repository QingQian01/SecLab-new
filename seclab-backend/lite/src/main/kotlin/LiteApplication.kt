package me.myot233.seclab.lite

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

// The course module still uses top-level package names. Avoid scanning the default package.
@SpringBootApplication(
    scanBasePackages = [
        "me.myot233.seclab.userservice", "me.myot233.seclab.imageservice",
        "controller", "service", "exception",
    ],
    nameGenerator = FullyQualifiedAnnotationBeanNameGenerator::class,
)
@EntityScan("me.myot233.seclab.userservice.entity", "entity")
@EnableJpaRepositories("me.myot233.seclab.userservice.repository", "repository")
class LiteApplication

fun main(args: Array<String>) {
    runApplication<LiteApplication>(*args)
}
