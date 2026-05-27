package com.taskportal.repository;

import com.taskportal.entity.Task;
import com.taskportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByUser(User user, Pageable pageable);

    List<Task> findByUser(User user);

    Optional<Task> findByIdAndUser(Long id, User user);

    @Query("SELECT t FROM Task t WHERE t.user = :user AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :kw, '%')))")
    Page<Task> searchByUserAndKeyword(@Param("user") User user,
                                      @Param("kw") String keyword,
                                      Pageable pageable);

    Page<Task> findByUserAndStatus(User user, Task.Status status, Pageable pageable);

    Page<Task> findByUserAndPriority(User user, Task.Priority priority, Pageable pageable);

    long countByUserAndStatus(User user, Task.Status status);
}
