package com.learningplatform.service;

import com.learningplatform.domain.Course;
import com.learningplatform.domain.CourseStatus;
import com.learningplatform.domain.EventType;
import com.learningplatform.domain.User;
import com.learningplatform.exception.BadRequestException;
import com.learningplatform.exception.NotFoundException;
import com.learningplatform.repository.CourseRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EventLogService eventLogService;
    private final UserService userService;

    public Course get(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course " + id + " not found"));
    }

    /** Course for a regular user: only published ones. */
    public Course getPublishedFor(Long id, User viewer) {
        Course course = get(id);
        if (course.getStatus() != CourseStatus.PUBLISHED
                && (viewer == null
                        || (!userService.isAdmin(viewer)
                                && !course.getAuthor().getId().equals(viewer.getId())))) {
            throw new NotFoundException("Course " + id + " not found");
        }
        return course;
    }

    /** Public catalog: only published courses. */
    public List<Course> catalog() {
        return courseRepository.findByStatusOrderByCreatedAtDesc(CourseStatus.PUBLISHED);
    }

    /** Author's courses (including drafts) — author workspace. */
    public List<Course> byAuthor(Long authorId) {
        return courseRepository.findByAuthorIdOrderByCreatedAtDesc(authorId);
    }

    @Transactional
    public Course create(User author, String title, String description) {
        userService.requireAuthor(author.getId());
        Course course = new Course(author, title, description);
        course = courseRepository.save(course);
        eventLogService.record(author, EventType.COURSE_CREATED,
                "course " + course.getId() + " (\"" + title + "\")");
        return course;
    }

    @Transactional
    public Course update(User editor, Long courseId, String title, String description) {
        Course course = getForEdit(editor, courseId);
        if (title != null) {
            course.setTitle(title);
        }
        if (description != null) {
            course.setDescription(description);
        }
        course.setUpdatedAt(Instant.now());
        eventLogService.record(editor, EventType.COURSE_UPDATED,
                "course " + course.getId());
        return courseRepository.save(course);
    }

    @Transactional
    public Course publish(User editor, Long courseId) {
        Course course = getForEdit(editor, courseId);
        if (course.getStatus() == CourseStatus.PUBLISHED) {
            throw new BadRequestException("Course is already published");
        }
        course.setStatus(CourseStatus.PUBLISHED);
        course.setUpdatedAt(Instant.now());
        eventLogService.record(editor, EventType.COURSE_PUBLISHED,
                "course " + course.getId() + " (\"" + course.getTitle() + "\")");
        return courseRepository.save(course);
    }

    /** A course may be edited only by its author (or an administrator). */
    public Course getForEdit(User editor, Long courseId) {
        Course course = get(courseId);
        if (!course.getAuthor().getId().equals(editor.getId()) && !userService.isAdmin(editor)) {
            throw new com.learningplatform.exception.ForbiddenException(
                    "Course may be edited only by its author");
        }
        return course;
    }
}