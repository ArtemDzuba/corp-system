package ru.sfedu.corp.dao;

import ru.sfedu.corp.exception.AppException;

import java.util.List;

public interface DataProvider<T> {

    void save(T entity) throws AppException;

    T loadById(Long id) throws AppException;

    void update(T entity) throws AppException;

    void deleteById(Long id) throws AppException;

    void saveAll(List<T> entities) throws AppException;

    List<T> loadAll() throws AppException;

    String getFilePath();
}