package com.gymforge.repository;


import com.gymforge.model.PasswordResets;
import com.gymforge.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class PasswordResetsRepository {

    private final EntityManager entityManager;

    public Optional<Integer> getUserIdByEmail(String email) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("GetUserIDByEmail");

        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, email);

        List<Object> result = query.getResultList();
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(((Number) result.get(0)).intValue());
    }

    public void createPasswordReset(Integer userId, String email, String codeHash) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("createpassword_resets");

        query.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);

        query.setParameter(1, userId);
        query.setParameter(2, email);
        query.setParameter(3, codeHash);

        query.execute();
    }

    public void incrementAttemptspassword_resets(Integer userId){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("incrementAttemptspassword_resets");

        query.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);

        query.setParameter(1, userId);
        query.execute();
    }

    public void deletepassword_resets(Integer userId){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("deletepassword_resets");

        query.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);

        query.setParameter(1, userId);
        query.execute();
    }


    public Optional<User> getPasswordresetbyId(Integer id) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("getPasswordresetbyId", PasswordResets.class);

        query.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
        query.setParameter(1, id);

        List<User> result = query.getResultList();
        return result.stream().findFirst();
    }

    public void markEmailSent(Integer id) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("markPasswordResetEmailSent");

        query.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
        query.setParameter(1, id);

        query.execute();
    }

    public Optional<PasswordResets> getPasswordResetByEmail(String email) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("getpassword_resetsByEmail", PasswordResets.class);

        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, email);

        List<PasswordResets> result = query.getResultList();
        return result.stream().findFirst();
    }

}