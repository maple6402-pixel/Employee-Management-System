package com.excelr;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
class Account {
    @Id String email;
    String hash;
    @Version Long revision;
}

interface Accounts extends JpaRepository<Account,String> {}
