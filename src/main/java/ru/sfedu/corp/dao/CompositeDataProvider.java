package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;


public class CompositeDataProvider<T> implements DataProvider<T> {
    private static final Logger log = LogManager.getLogger(CompositeDataProvider.class);

    private final List<DataProvider<T>> providers = new ArrayList<>();
    private final DataProvider<T> primaryProvider;

    public CompositeDataProvider(DataProvider<T> primaryProvider, DataProvider<T>... otherProviders) {
        this.primaryProvider = primaryProvider;
        this.providers.add(primaryProvider);
        for (DataProvider<T> p : otherProviders) {
            this.providers.add(p);
        }
        log.info("CompositeDataProvider: создано хранилище с " + providers.size() + " провайдерами");
    }

    @Override
    public void save(T entity) throws AppException {
        AppException lastError = null;
        int successCount = 0;

        for (DataProvider<T> provider : providers) {
            try {
                provider.save(entity);
                successCount++;
            } catch (AppException e) {
                log.warn("CompositeDataProvider: ошибка сохранения в " + provider.getFilePath() + ": " + e.getMessage());
                lastError = e;
            }
        }

        if (successCount == 0 && lastError != null) {
            throw new AppException("Не удалось сохранить ни в одно хранилище: " + lastError.getMessage(), lastError);
        }
    }

    @Override
    public void saveAll(List<T> entities) throws AppException {
        if (entities == null) return;

        AppException lastError = null;
        int successCount = 0;

        for (DataProvider<T> provider : providers) {
            try {
                provider.saveAll(entities);
                successCount++;
                log.debug("CompositeDataProvider: список из " + entities.size() + " сущностей сохранен в " + provider.getFilePath());
            } catch (AppException e) {
                log.warn("CompositeDataProvider: ошибка сохранения списка в " + provider.getFilePath() + ": " + e.getMessage());
                lastError = e;
            }
        }

        if (successCount == 0 && lastError != null) {
            throw new AppException("Не удалось сохранить ни в одно хранилище: " + lastError.getMessage(), lastError);
        }

        log.info("CompositeDataProvider: список из " + entities.size() + " сущностей успешно сохранен в " + successCount + " из " + providers.size() + " хранилищ");
    }

    @Override
    public T loadById(Long id) throws AppException {
        return primaryProvider.loadById(id);
    }

    @Override
    public List<T> loadAll() throws AppException {
        return primaryProvider.loadAll();
    }

    @Override
    public void deleteById(Long id) throws AppException {
        AppException lastError = null;
        int successCount = 0;

        for (DataProvider<T> provider : providers) {
            try {
                provider.deleteById(id);
                successCount++;
            } catch (AppException e) {
                log.warn("CompositeDataProvider: ошибка удаления из " + provider.getFilePath() + ": " + e.getMessage());
                lastError = e;
            }
        }

        if (successCount == 0 && lastError != null) {
            throw new AppException("Не удалось удалить ни из одного хранилища: " + lastError.getMessage(), lastError);
        }
    }

    @Override
    public void update(T entity) throws AppException {
        AppException lastError = null;
        int successCount = 0;

        for (DataProvider<T> provider : providers) {
            try {
                provider.update(entity);
                successCount++;
            } catch (AppException e) {
                log.warn("CompositeDataProvider: ошибка обновления в " + provider.getFilePath() + ": " + e.getMessage());
                lastError = e;
            }
        }

        if (successCount == 0 && lastError != null) {
            throw new AppException("Не удалось обновить ни в одном хранилище: " + lastError.getMessage(), lastError);
        }
    }

    @Override
    public String getFilePath() {
        StringBuilder sb = new StringBuilder("Composite[");
        for (int i = 0; i < providers.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(providers.get(i).getFilePath());
        }
        sb.append("]");
        return sb.toString();
    }

    public List<DataProvider<T>> getProviders() {
        return providers;
    }
}