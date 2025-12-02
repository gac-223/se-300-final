package com.se300.store.repository.integration;

import com.se300.store.data.DataManager;
import com.se300.store.model.Store;
import com.se300.store.model.User;
import com.se300.store.repository.StoreRepository;
import com.se300.store.repository.UserRepository;
import org.junit.jupiter.api.*;

import java.util.Map;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;

/**
 * RepositoryIntegrationTest is designed to perform integration tests
 * for repository classes, ensuring their functionality and verifying
 * operations such as persistence, updates, deletions, and concurrency.
 */
@DisplayName("Repository Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RepositoryIntegrationTest {

    //TODO: Implement Integration Tests for the Smart Store Repositories

    private static DataManager dataManager;
    private static StoreRepository storeRepository;
    private static UserRepository userRepository;

    @BeforeAll
    public static void setUpClass() {
        dataManager = DataManager.getInstance();
        dataManager.clear();

        storeRepository = new StoreRepository(dataManager);
        userRepository = new UserRepository(dataManager);
    }

    @AfterEach
    public void setUp() {
        dataManager.clear() ;
    }

    @Test
    @Order(1)
    @DisplayName("Integration: Save multiple stores and verify persistence")
    public void testSaveMultipleStores() {
        Store store1 = new Store("1", "123 1st St", "Store 1") ;
        Store store2 = new Store("2", "456 2nd St", "Store 2") ;
        Store store3 = new Store("3", "789 3rd St", "Store 3") ;


        storeRepository.save(store1) ;
        storeRepository.save(store2) ;
        storeRepository.save(store3) ;

        assertEquals(3, storeRepository.findAll().size(), "Should only have 3 stores") ;
        assertTrue(storeRepository.existsById("1"), "Store should exist") ;
        assertTrue(storeRepository.existsById("2"),"Store should exist") ;
        assertTrue(storeRepository.existsById("3"), "Store should exist") ;

        Optional<Store> store1_test = storeRepository.findById("1") ;
        assertTrue(store1_test.isPresent(), "Store should be retrievable") ;
        assertEquals("1", store1_test.get().getId(), "Store id should match") ;
        assertEquals("123 1st St", store1_test.get().getAddress(), "Store address should match") ;
        assertEquals("Store 1", store1_test.get().getDescription(), "Store description should match") ;

    }

    @Test
    @Order(2)
    @DisplayName("Integration: Update store and verify changes")
    public void testUpdateStore() {

        Store new_store = new Store("4", "123 Main St", "Store 4") ;
        storeRepository.save(new_store) ;

        new_store.setAddress("456 New St") ;
        new_store.setDescription("New Description");

        storeRepository.save(new_store) ;

        assertTrue(storeRepository.existsById("4"), "Store should exist") ;

        Optional<Store> returned_store = storeRepository.findById("4") ;
        assertTrue(returned_store.isPresent(), "Store should be retrievable") ;
        assertEquals("4", returned_store.get().getId(), "Store id should match") ;
        assertEquals("456 New St", returned_store.get().getAddress(), "Store address should match update") ;
        assertEquals("New Description", returned_store.get().getDescription(), "Store description should match update") ;
    }

    @Test
    @Order(3)
    @DisplayName("Integration: Delete store and verify removal")
    public void testDeleteStore() {
        Store store1 = new Store("1", "123 1st St", "Store 1") ;

        storeRepository.save(store1) ;

        assertTrue(storeRepository.existsById("1"), "Store should exist") ;

        storeRepository.delete("1") ;

        assertFalse(storeRepository.existsById("1"), "Store should be deleted/not exist") ;
    }

    @Test
    @Order(4)
    @DisplayName("Integration: Register multiple users and verify")
    public void testRegisterMultipleUsers() {
        User user1 = new User("One@email.com", "pass1", "user1") ;
        User user2 = new User("Two@email.com", "pass2", "user2") ;
        User user3 = new User("Three@email.com", "pass3", "user3") ;

        userRepository.save(user1) ;
        userRepository.save(user2) ;
        userRepository.save(user3) ;

        assertEquals(3, userRepository.findAll().size(), "Should only have 3 users") ;
        assertTrue(userRepository.existsByEmail("One@email.com"), "user should exist") ;
        assertTrue(userRepository.existsByEmail("Two@email.com"), "user should exist") ;
        assertTrue(userRepository.existsByEmail("Three@email.com"), "user should exist") ;


        Optional<User> test_user = userRepository.findByEmail("One@email.com") ;

        assertTrue(test_user.isPresent(), "User should be retrievable") ;
        assertEquals("One@email.com", test_user.get().getEmail(), "User email should match") ;
        assertEquals("pass1", test_user.get().getPassword(), "User password should match") ;
        assertEquals("user1", test_user.get().getName(), "User name should match") ;

    }

    @Test
    @Order(5)
    @DisplayName("Integration: Update user and verify changes")
    public void testUpdateUser() {

        User user4 = new User("Four@email.com", "pass4", "user4") ;

        userRepository.save(user4) ;

        user4.setPassword("newPass4") ;
        user4.setName("newName4") ;

        userRepository.save(user4) ;

        assertTrue(userRepository.existsByEmail("Four@email.com"), "User should exist") ;

        Optional<User> test_user = userRepository.findByEmail("Four@email.com") ;

        assertTrue(test_user.isPresent(), "User should be retrievable") ;
        assertEquals("Four@email.com", test_user.get().getEmail(), "User email should match") ;
        assertEquals("newPass4", test_user.get().getPassword(), "User password should match update") ;
        assertEquals("newName4", test_user.get().getName(), "User name should match update") ;

    }

    @Test
    @Order(6)
    @DisplayName("Integration: Cross-repository data consistency")
    public void testCrossRepositoryConsistency() {

        Store store1 = new Store("1", "123 1st St", "Store 1") ;
        Store store2 = new Store("2","456 2nd St", "Store 2") ;
        User user1 = new User("One@email.com", "pass1", "user1") ;

        storeRepository.save(store1) ;
        storeRepository.save(store2) ;
        userRepository.save(user1) ;

        assertTrue(storeRepository.existsById("1"), "Store should exist");
        assertTrue(storeRepository.existsById("2"), "Store should exist");
        assertTrue(userRepository.existsByEmail("One@email.com"), "User should exist");

        storeRepository.delete("1");

        assertFalse(storeRepository.existsById("11"), "Store should be deleted");
        assertTrue(storeRepository.existsById("2"), "Store should exist after Store 1 delete");
        assertTrue(userRepository.existsByEmail("One@email.com"), "User should exist after Store 1 delete");
        
        dataManager.clear();
        assertFalse(storeRepository.existsById("2"), "Store should not exist after clearing dataManager");
        assertFalse(userRepository.existsByEmail("One@email.com"),"User should not exist after clearing dataManager");
    }

    @Test
    @Order(7)
    @DisplayName("Integration: Concurrent repository operations")
    public void testConcurrentOperations() {

        for (int i = 0 ; i < 10 ; ++i) {
            Store newStore = new Store("" + i, "" + i + " " + i + " St", "Store " + i) ;
            User newUser = new User("" + i + "@email.com", "" + i + "pass", "User" + i) ;
            storeRepository.save(newStore) ;
            userRepository.save(newUser) ;
        }

        assertEquals(10, storeRepository.findAll().size(), "Should have 10 Stores") ;
        assertEquals(10, userRepository.findAll().size(), "Should have 10 Users") ;

        for (int i=0 ; i<10 ; ++i) {
            assertTrue(storeRepository.existsById("" + i), "Store should exist") ;
            assertTrue(userRepository.existsByEmail("" + i + "@email.com"), "User should exist") ;
        }


    }
}
