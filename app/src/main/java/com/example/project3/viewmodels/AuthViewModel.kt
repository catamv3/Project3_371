package com.example.project3.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project3.data.entities.User
import com.example.project3.data.entities.UserType
import com.example.project3.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for authentication (login and registration) functionality.
 * Manages UI state and business logic for user authentication.
 *
 * @property userRepository Repository for user data operations
 */
class AuthViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    // Login state
    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

    // Registration state
    private val _registrationState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registrationState: StateFlow<AuthState> = _registrationState.asStateFlow()

    // Current logged-in user
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Login form state
    private val _loginForm = MutableStateFlow(LoginFormState())
    val loginForm: StateFlow<LoginFormState> = _loginForm.asStateFlow()

    // Registration form state
    private val _registrationForm = MutableStateFlow(RegistrationFormState())
    val registrationForm: StateFlow<RegistrationFormState> = _registrationForm.asStateFlow()

    /**
     * Update login form fields.
     */
    fun updateLoginUsername(value: String) {
        _loginForm.update { it.copy(username = value) }
    }

    fun updateLoginPassword(value: String) {
        _loginForm.update { it.copy(password = value) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginForm.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    /**
     * Update registration form fields.
     */
    fun updateFirstName(value: String) {
        _registrationForm.update { it.copy(firstName = value) }
    }

    fun updateLastName(value: String) {
        _registrationForm.update { it.copy(lastName = value) }
    }

    fun updateEmail(value: String) {
        _registrationForm.update { it.copy(email = value) }
    }

    fun updateUsername(value: String) {
        _registrationForm.update { it.copy(username = value) }
    }

    fun updatePassword(value: String) {
        _registrationForm.update { it.copy(password = value) }
    }

    fun updateConfirmPassword(value: String) {
        _registrationForm.update { it.copy(confirmPassword = value) }
    }

    fun toggleRegistrationPasswordVisibility() {
        _registrationForm.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun toggleRegistrationConfirmPasswordVisibility() {
        _registrationForm.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    fun updateUserType(userType: UserType) {
        _registrationForm.update { it.copy(userType = userType) }
    }

    /**
     * Attempt to log in a user with username and password.
     */
    fun login() {
        viewModelScope.launch {
            _loginState.value = AuthState.Loading

            val (username, password) = _loginForm.value.let { it.username to it.password }

            if (username.isBlank() || password.isBlank()) {
                _loginState.value = AuthState.Error("Please enter username and password")
                return@launch
            }

            val user = userRepository.authenticateUser(username, password)
            if (user != null) {
                _currentUser.value = user
                _loginState.value = AuthState.Success(user)
                _loginForm.value = LoginFormState()
            } else {
                _loginState.value = AuthState.Error("Invalid username or password")
            }
        }
    }

    /**
     * Register a new user account.
     */
    fun register() {
        viewModelScope.launch {
            _registrationState.value = AuthState.Loading

            val registration = _registrationForm.value
            val firstName = registration.firstName
            val lastName = registration.lastName
            val email = registration.email
            val username = registration.username
            val password = registration.password
            val confirmPassword = registration.confirmPassword
            val userType = registration.userType

            // Validation
            when {
                firstName.isBlank() || lastName.isBlank() || email.isBlank() ||
                        username.isBlank() || password.isBlank() -> {
                    _registrationState.value = AuthState.Error("Please fill in all fields")
                    return@launch
                }
                password != confirmPassword -> {
                    _registrationState.value = AuthState.Error("Passwords do not match")
                    return@launch
                }
                password.length < 6 -> {
                    _registrationState.value = AuthState.Error("Password must be at least 6 characters")
                    return@launch
                }
                userRepository.isUsernameExists(username) -> {
                    _registrationState.value = AuthState.Error("Username already exists")
                    return@launch
                }
                userRepository.isEmailExists(email) -> {
                    _registrationState.value = AuthState.Error("Email already registered")
                    return@launch
                }
            }

            // Create new user
            val newUser = User(
                firstName = firstName,
                lastName = lastName,
                email = email,
                username = username,
                password = password,
                userType = userType
            )

            val userId = userRepository.registerUser(newUser)
            if (userId > 0) {
                val registeredUser = userRepository.getUserById(userId.toInt())
                _currentUser.value = registeredUser
                _registrationState.value = AuthState.Success(registeredUser!!)
                _registrationForm.value = RegistrationFormState()
            } else {
                _registrationState.value = AuthState.Error("Registration failed")
            }
        }
    }

    /**
     * Log out the current user.
     */
    fun logout() {
        _currentUser.value = null
        _loginState.value = AuthState.Idle
        _registrationState.value = AuthState.Idle
        _loginForm.value = LoginFormState()
        _registrationForm.value = RegistrationFormState()
    }

    /**
     * Reset authentication state (used after navigation).
     */
    fun resetAuthState() {
        _loginState.value = AuthState.Idle
        _registrationState.value = AuthState.Idle
    }
}

/**
 * Sealed class representing different states of authentication operations.
 */
sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

/**
 * State holder for login form fields.
 */
data class LoginFormState(
    val username: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false
)

/**
 * State holder for registration form fields.
 */
data class RegistrationFormState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val userType: UserType = UserType.KID,
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false
)
