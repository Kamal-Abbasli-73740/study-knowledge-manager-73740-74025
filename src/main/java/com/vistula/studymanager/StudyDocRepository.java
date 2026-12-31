package com.vistula.studymanager;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StudyDocRepository extends MongoRepository<StudyDoc, String> {

    List<StudyDoc> findAllByOrderByUpdatedAtDesc();
}
