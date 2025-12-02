package com.se300.store.repository.unit;

import com.se300.store.data.DataManager;
import com.se300.store.model.Store;
import com.se300.store.model.User;
import com.se300.store.repository.StoreRepository;
import com.se300.store.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the Repository classes including StoreRepository and UserRepository.
 * This test class uses JUnit 5 and Mockito frameworks to verify the expected behavior
 * of the repository operations with mocked dependencies.
 */
@DisplayName("Repository Unit Tests")
@ExtendWith(MockitoExtension.class)
public class RepositoryUnitTest {

    //TODO: Implement Unit Tests for the Smart Store Repositories

    @Mock
    private DataManager dataManager;

    private StoreRepository storeRepository;
    private UserRepository userRepository;

    private static final String STORES_KEY = "stores";
    private static final String USERS_KEY = "users";

    private Map<String, Store> storeMap ;
    private Map<String, User> userMap ;

    @BeforeEach
    public void setUp() {

        storeMap = new HashMap<>() ;
        userMap = new HashMap<>() ;

        // closeable = MockitoAnnotations.openMocks(this) ;
        this.storeRepository = new StoreRepository(dataManager) ;
        this.userRepository = new UserRepository(dataManager) ;


        // lenient - gives an epsilon value to precision
        lenient().when(dataManager.get(STORES_KEY)).thenReturn(storeMap) ;
        lenient().when(dataManager.get(USERS_KEY)).thenReturn(userMap) ;

        lenient().when(dataManager.containsKey(STORES_KEY)).thenReturn(true) ;
        lenient().when(dataManager.containsKey(USERS_KEY)).thenReturn(true) ;

        

        
    }

    @AfterEach
    public void tearDown() throws Exception {
        storeMap.clear() ;
        userMap.clear() ;
    }

    @Test
    @DisplayName("Test StoreRepository save with mocked DataManager")
    public void testStoreRepositorySave() {

        // Arrange
        Store store1 = new Store("1", "123 1st St", "Store One") ;

        // Act
        storeRepository.save(store1) ;

        // Assert
        verify(dataManager).get(STORES_KEY) ;
        verify(dataManager).put(STORES_KEY, this.storeMap) ;
        assertTrue(storeRepository.existsById("1"), "Store should exist") ;

        // Act
        Optional<Store> store1Optional = storeRepository.findById("1") ;

        // Assert
        assertTrue(store1Optional.isPresent(), "Store should be retrievable") ;
        assertEquals("1", store1Optional.get().getId());
        assertEquals("123 1st St", store1Optional.get().getAddress());
        assertEquals("Store One", store1Optional.get().getDescription());


    }

    @Test
    @DisplayName("Test StoreRepository findById with mocked DataManager")
    public void testStoreRepositoryFindById() {

        // arrange
        Store store1 = new Store("1", "123 1st St", "Store One") ;

        storeRepository.save(store1) ;

        // act
        Optional<Store> store1Optional = storeRepository.findById("1") ;

        // assert
        verify(dataManager, times(2)).get(STORES_KEY) ;

        assertTrue(store1Optional.isPresent(), "Store should be retrievable") ;
        assertEquals("1", store1Optional.get().getId());
        assertEquals("123 1st St", store1Optional.get().getAddress());
        assertEquals("Store One", store1Optional.get().getDescription());
    }

    @Test
    @DisplayName("Test StoreRepository existsById with mocked DataManager")
    public void testStoreRepositoryExistsById() {

        // arrange
        Store store1 = new Store("1", "123 1st St", "Store One") ;

        storeRepository.save(store1) ;

        // act
        boolean exists = storeRepository.existsById("1") ;

        // assert
        assertTrue(exists, "Store should exist") ;

        verify(dataManager, times(2)).get(STORES_KEY) ;

        
    }

    @Test
    @DisplayName("Test StoreRepository delete with mocked DataManager")
    public void testStoreRepositoryDelete() {

        // arrange
        Store store1 = new Store("1", "123 1st St", "Store One") ;

        storeRepository.save(store1) ;

        verify(dataManager).put(STORES_KEY, storeMap) ;


        // act
        storeRepository.delete("1") ;

        // assert
        verify(dataManager, times(2)).get(STORES_KEY) ;

        assertFalse(storeRepository.existsById("1"), "Store should be deleted") ;


    }

    @Test
    @DisplayName("Test StoreRepository findAll with mocked DataManager")
    public void testStoreRepositoryFindAll() {

        // arrange
        Store store1 = new Store("1", "123 1st St", "Store One") ;
        Store store2 = new Store("2", "456 2nd St", "Store Two") ;

        storeRepository.save(store1) ;
        storeRepository.save(store2) ;

        // act
        Map<String, Store> returnedMap = storeRepository.findAll() ;

        // assert
        verify(dataManager, times(3)).get(STORES_KEY) ;

        assertEquals(2, returnedMap.size(), "Should have 2 stores") ;
        assertTrue(storeRepository.existsById("1"), "Store should exist") ;
        assertTrue(storeRepository.existsById("2"), "Store should exist") ;

    }

    @Test
    @DisplayName("Test UserRepository save with mocked DataManager")
    public void testUserRepositorySave() {
        // arrange
        User user1 = new User("one@email.com", "onePass", "UserOne") ;

        // act
        userRepository.save(user1) ;

        // assert
        verify(dataManager).get(USERS_KEY) ;
        verify(dataManager).put(USERS_KEY, this.userMap) ;

        assertTrue(userRepository.existsByEmail("one@email.com"), "User should exist") ;

        Optional<User> userOptional = userRepository.findByEmail("one@email.com") ;

        assertTrue(userOptional.isPresent(), "User should be retrievable") ;
        assertEquals("one@email.com", userOptional.get().getEmail());
        assertEquals("onePass", userOptional.get().getPassword());
        assertEquals("UserOne", userOptional.get().getName());
    }

    @Test
    @DisplayName("Test UserRepository findByEmail with mocked DataManager")
    public void testUserRepositoryFindByEmail() {

        // arrange
        User user1 = new User("one@email.com", "onePass", "UserOne") ;

        userRepository.save(user1) ;

        // act
        Optional<User> userOptional = userRepository.findByEmail("one@email.com") ;

        // assert
        verify(dataManager, times(2)).get(USERS_KEY) ;

        assertTrue(userOptional.isPresent(), "User should be retrievable") ;
        assertEquals("one@email.com", userOptional.get().getEmail());
        assertEquals("onePass", userOptional.get().getPassword());
        assertEquals("UserOne", userOptional.get().getName());
    }

    @Test
    @DisplayName("Test UserRepository existsByEmail with mocked DataManager")
    public void testUserRepositoryExistsByEmail() {

        // arrange
        User user1 = new User("one@email.com", "onePass", "UserOne") ;

        userRepository.save(user1) ;

        // act
        boolean exists = userRepository.existsByEmail("one@email.com") ;

        // assert
        assertTrue(exists, "User should exist") ;

        verify(dataManager, times(2)).get(USERS_KEY) ;
    }

    @Test
    @DisplayName("Test UserRepository delete with mocked DataManager")
    public void testUserRepositoryDelete() {

        // arrange
        User user1 = new User("one@email.com", "onePass", "UserOne") ;

        userRepository.save(user1) ;

        verify(dataManager).put(USERS_KEY, userMap) ;


        // act
        userRepository.delete("one@email.com") ;

        // assert
        verify(dataManager, times(2)).get(USERS_KEY) ;

        assertFalse(userRepository.existsByEmail("one@email.com"), "User should be deleted") ;
    }

    @Test
    @DisplayName("Test UserRepository findAll with mocked DataManager")
    public void testUserRepositoryFindAll() {

        // arrange
        User user1 = new User("one@email.com", "onePass", "UserOne") ;
        User user2 = new User("two@email.com", "twoPass", "UserTwo") ;

        userRepository.save(user1) ;
        userRepository.save(user2) ;

        // act
        Map<String, User> returnedMap = userRepository.findAll() ;

        // assert
        verify(dataManager, times(3)).get(USERS_KEY) ;
        verify(dataManager, times(2)).put(USERS_KEY, userMap) ;


        assertEquals(2, returnedMap.size(), "Should have 2 users") ;
        assertTrue(userRepository.existsByEmail("one@email.com"), "User should exist") ;
        assertTrue(userRepository.existsByEmail("two@email.com"), "User should exist") ;

    }

    @Test
    @DisplayName("Test Repository operations with null DataManager response")
    public void testRepositoryWithNullDataManager() {

        User user1 = new User("one@email.com", "onePass", "UserOne") ;
        Store store1 = new Store("1", "123 1st St", "Store One") ;

        userRepository.save(user1) ;
        storeRepository.save(store1) ;

        // testing when dtabase connection is null
        lenient().when(dataManager.get(anyString())).thenReturn(null) ;

        assertTrue(userMap.containsKey("one@email.com"), "Cache should still contain user") ;
        assertTrue(storeMap.containsKey("1"), "Cache should still contain store") ;

        verify(dataManager, times(2)).get(anyString()) ;

    }
}