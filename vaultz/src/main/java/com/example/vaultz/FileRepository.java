package com.example.vaultz;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FileRepository extends JpaRepository<StoredFile, Long> {

    List<StoredFile> findByUserId(Long userId);
}
