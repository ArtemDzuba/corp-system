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
        try {
            log.debug("AbstractRequestCommentDao.getRequestCommentById: поиск по ID=" + id);
            return comments.stream()
                    .filter(c -> c.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Комментарий с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.getRequestCommentById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска комментария", e);
        }
    }

    public List<RequestComment> getAllRequestComments() throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.getAllRequestComments: получение всех комментариев");
            return new ArrayList<>(comments);
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.getAllRequestComments: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка комментариев", e);
        }
    }

    public List<RequestComment> findCommentsByRequest(Integer requestId) throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.findCommentsByRequest: поиск комментариев заявки ID=" + requestId);
            return comments.stream()
                    .filter(c -> c.getRequestId() != null && c.getRequestId().equals(requestId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.findCommentsByRequest: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска комментариев по заявке", e);
        }
    }

    public List<RequestComment> findCommentsByAuthor(Integer authorId) throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.findCommentsByAuthor: поиск комментариев автора ID=" + authorId);
            return comments.stream()
                    .filter(c -> c.getAuthorId() != null && c.getAuthorId().equals(authorId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.findCommentsByAuthor: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска комментариев по автору", e);
        }
    }
    public void updateRequestComment(RequestComment comment) throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.updateRequestComment: обновление комментария ID=" + comment.getId());
            boolean updated = false;
            for (int i = 0; i < comments.size(); i++) {
                if (comments.get(i).getId().equals(comment.getId())) {
                    comments.set(i, comment);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Комментарий с ID=" + comment.getId() + " не найден для обновления");
            }
            log.info("AbstractRequestCommentDao.updateRequestComment: комментарий обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.updateRequestComment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления комментария", e);
        }
    }

    public void deleteRequestComment(Integer id) throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.deleteRequestComment: удаление комментария ID=" + id);
            boolean removed = comments.removeIf(c -> c.getId().equals(id));
            if (!removed) {
                throw new AppException("Комментарий с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractRequestCommentDao.deleteRequestComment: комментарий удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.deleteRequestComment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления комментария", e);
        }
    }
}