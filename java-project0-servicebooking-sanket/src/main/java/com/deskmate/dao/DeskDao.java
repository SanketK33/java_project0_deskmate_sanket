package com.deskmate.dao;

import java.awt.List;
import java.util.Optional;

import com.deskmate.model.Desk;

public interface DeskDao {
    long insertDesk(String code, String name);
    void deactivateDesk(long deskId);
    Optional<Desk> findByCode(String code);
    List listActive();
}
