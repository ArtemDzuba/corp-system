package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.RequestComment;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRequestCommentDao {
    private static final Logger log = LogManager.getLogger(AbstractRequestCommentDao.class);
    protected List<RequestComment> comments = new ArrayList<>();
    private int nextId = 1;

    public void addRequestComment(RequestComment comment) throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.addRequestComment: добавление комментария");
            if (comment.getId() == null) {
                comment.setId(nextId++);
            }
            comments.add(comment);
            log.info("AbstractRequestCommentDao.addRequestComment: комментарий добавлен с ID=" + comment.getId());
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.addRequestComment: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить комментарий", e);
        }
    }

    public RequestComment getRequestCommentById(Integer id) throws AppException {
        log.debug("AbstractRequestCommentDao.getRequestCommentById: поиск по ID=" + id);
        for (RequestComment c : comments) {
            if (c.getId() != null && c.getId().equals(id)) {
                return c;
            }
        }
        throw new AppException("Комментарий с ID=" + id + " не найден");
    }

    public List<RequestComment> getAllRequestComments() throws AppException {
        log.debug("AbstractRequestCommentDao.getAllRequestComments: получение всех комментариев");
        return new ArrayList<>(comments);
    }

    public List<RequestComment> findCommentsByRequest(Integer requestId) throws AppException {
        log.debug("AbstractRequestCommentDao.findCommentsByRequest: поиск комментариев заявки ID=" + requestId);
        List<RequestComment> result = new ArrayList<>();
        for (RequestComment c : comments) {
            if (c.getRequestId() != null && c.getRequestId().equals(requestId)) {
                result.add(c);
            }
        }
        return result;
    }

    public List<RequestComment> findCommentsByAuthor(Integer authorId) throws AppException {
        log.debug("AbstractRequestCommentDao.findCommentsByAuthor: поиск комментариев автора ID=" + authorId);
        List<RequestComment> result = new ArrayList<>();
        for (RequestComment c : comments) {
            if (c.getAuthorId() != null && c.getAuthorId().equals(authorId)) {
                result.add(c);
            }
        }
        return result;
    }

    public void updateRequestComment(RequestComment comment) throws AppException {
        log.debug("AbstractRequestCommentDao.updateRequestComment: обновление комментария ID=" + comment.getId());
        for (int i = 0; i < comments.size(); i++) {
            if (comments.get(i).getId() != null && comments.get(i).getId().equals(comment.getId())) {
                comments.set(i, comment);
                log.info("AbstractRequestCommentDao.updateRequestComment: комментарий обновлен");
                return;
            }
        }
        throw new AppException("Комментарий с ID=" + comment.getId() + " не найден для обновления");
    }

    public void deleteRequestComment(Integer id) throws AppException {
        log.debug("AbstractRequestCommentDao.deleteRequestComment: удаление комментария ID=" + id);
        for (int i = 0; i < comments.size(); i++) {
            if (comments.get(i).getId() != null && comments.get(i).getId().equals(id)) {
                comments.remove(i);
                log.info("AbstractRequestCommentDao.deleteRequestComment: комментарий удален");
                return;
            }
        }
        throw new AppException("Комментарий с ID=" + id + " не найден для удаления");
    }
}