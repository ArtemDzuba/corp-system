package ru.sfedu.corp.dao;

import ru.sfedu.corp.exception.AppException;

import java.util.List;

public interface DataProvider<T> {
    void saveAll(List<T> entities) throws AppException;

    List<T> loadAll() throws AppException;

    String getFilePath();
}