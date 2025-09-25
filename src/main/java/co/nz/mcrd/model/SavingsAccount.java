package co.nz.mcrd.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tbl_SavingsAccount")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavingsAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "nick_name")
    private String nickName;

}
