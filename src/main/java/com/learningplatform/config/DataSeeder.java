package com.learningplatform.config;

import com.learningplatform.domain.Course;
import com.learningplatform.domain.CourseStatus;
import com.learningplatform.domain.Material;
import com.learningplatform.domain.MaterialAccess;
import com.learningplatform.domain.MaterialStatus;
import com.learningplatform.domain.MaterialType;
import com.learningplatform.domain.Role;
import com.learningplatform.domain.User;
import com.learningplatform.repository.CourseRepository;
import com.learningplatform.repository.MaterialRepository;
import com.learningplatform.repository.RoleRepository;
import com.learningplatform.repository.UserRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seed data for the demo: roles, accounts, two published courses
 * by the author with free and paid materials.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final MaterialRepository materialRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = role("User", "Subscriptions, access to materials, reviews");
        Role authorRole = role("Author", "Creating/editing courses and materials");
        Role adminRole = role("Administrator",
                "User management, request approval, journal");

        User admin = user("admin", "admin@example.com",
                "System Administrator", adminRole);
        User author = user("author", "author@example.com",
                "Maria Ivanova", authorRole);
        User student = user("student", "student@example.com",
                "Course Student", userRole);

        if (courseRepository.count() == 0) {
            Course sql = courseRepository.save(new Course(author,
                    "Databases: from zero to PostgreSQL",
                    "Designing databases: normalization, indexes, constraints, DDL."));
            material(sql, "Introduction to relational databases", MaterialType.TEXT,
                    MaterialAccess.FREE, "A free intro lesson: what tables and relationships are.", 1);
            material(sql, "Indexes: how they work", MaterialType.TEXT,
                    MaterialAccess.PAID, "B-tree, composite and partial indexes.", 2);
            material(sql, "Lecture: normalization", MaterialType.VIDEO,
                    MaterialAccess.PAID, "video/normalization.mp4", 3);
            material(sql, "Schema design checklist", MaterialType.DOCUMENT,
                    MaterialAccess.FREE, "docs/checklist.pdf", 4);
            publish(sql);

            Course java = courseRepository.save(new Course(author,
                    "Java: basics for beginners",
                    "Java basics course: from variables to collections."));
            material(java, "First program", MaterialType.TEXT,
                    MaterialAccess.FREE, "Hello, world! and the project structure.", 1);
            publish(java);

            Course draft = courseRepository.save(new Course(author,
                    "Draft: course in development",
                    "This course is not published yet and must not appear in the catalog."));
            material(draft, "Unread material", MaterialType.TEXT,
                    MaterialAccess.PAID, "Only the author can see the draft.", 1);

            log.info("Demo data loaded: admin/admin123, author/author123, student/student123");
        }
    }

    private Role role(String name, String rights) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name, rights)));
    }

    private User user(String login, String email, String fullName, Role role) {
        if (userRepository.findByLogin(login).isPresent()) {
            return userRepository.findByLogin(login).orElseThrow();
        }
        User u = new User(role, login, encoder.encode(login + "123"), fullName, email);
        return userRepository.save(u);
    }

    private void material(Course course, String title, MaterialType type,
                          MaterialAccess access, String content, int sortOrder) {
        Material m = new Material(course, title, type, access, content, sortOrder);
        m.setStatus(MaterialStatus.PUBLISHED);
        materialRepository.save(m);
    }

    private void publish(Course course) {
        course.setStatus(CourseStatus.PUBLISHED);
        course.setUpdatedAt(Instant.now());
        courseRepository.save(course);
    }
}