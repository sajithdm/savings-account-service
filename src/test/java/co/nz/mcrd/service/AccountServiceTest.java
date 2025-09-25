package co.nz.mcrd.service;

import co.nz.mcrd.dto.AccountResponse;
import co.nz.mcrd.dto.CreateAccountRequest;
import co.nz.mcrd.model.SavingsAccount;
import co.nz.mcrd.repository.AccountRepository;
import co.nz.mcrd.validation.AccountValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @InjectMocks
    private AccountService service;

    @Mock
    private AccountRepository repository;

    @Mock
    private AccountValidator validator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void whenCreateAccount_withValidRequest_thenSuccess() {
        CreateAccountRequest request = new CreateAccountRequest("Sajith", "travelfund");

        when(repository.countByCustomerName("Sajith")).thenReturn(2L);

        SavingsAccount savedAccount = SavingsAccount.builder()
                .id(1L)
                .accountNumber("1234567890")
                .customerName("Sajith")
                .nickName("travelfund")
                .build();
        when(repository.save(any(SavingsAccount.class))).thenReturn(savedAccount);

        AccountResponse response = service.createAccount(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Sajith", response.customerName());
        assertEquals("travelfund", response.nickName());
        assertEquals("1234567890", response.accountNumber());

        verify(repository, times(1)).save(any(SavingsAccount.class));
    }

    @Test
    void whenGetAllAccounts_thenReturnsList() {
        SavingsAccount acc1 = SavingsAccount.builder()
                .id(1L).accountNumber("1111111111").customerName("James").nickName("emergencyfund").build();
        SavingsAccount acc2 = SavingsAccount.builder()
                .id(2L).accountNumber("2222222222").customerName("Dani").nickName("shopping").build();

        when(repository.findAll()).thenReturn(List.of(acc1, acc2));

        List<AccountResponse> result = service.getAllAccounts();

        assertEquals(2, result.size());
        assertEquals("James", result.get(0).customerName());
        assertEquals("Dani", result.get(1).customerName());

        verify(repository, times(1)).findAll();
    }

    @Test
    void whenCreateAccount_exceedsMaxAccounts_thenThrowsException() {
        CreateAccountRequest req = new CreateAccountRequest("Sam", "Savings1");
        when(repository.countByCustomerName("Sam")).thenReturn(5L);
        doThrow(new IllegalStateException("Single customer cannot create more than 5 accounts"))
                .when(validator).validateAccountLimit(5L);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service.createAccount(req));

        assertEquals("Single customer cannot create more than 5 accounts", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void whenCreateAccount_withOffensiveNickName_thenThrowsException() {
        CreateAccountRequest req = new CreateAccountRequest("Roshan", "badWord");
        when(repository.countByCustomerName("Roshan")).thenReturn(0L);
        doThrow(new IllegalArgumentException("Nickname is offensive, please choose another"))
                .when(validator).validateNickName("badWord");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.createAccount(req));

        assertEquals("Nickname is offensive, please choose another", exception.getMessage());
        verify(repository, never()).save(any());
    }


}