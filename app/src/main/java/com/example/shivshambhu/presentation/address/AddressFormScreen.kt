package com.example.shivshambhu.presentation.address

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.shivshambhu.data.model.SavedAddress

data class AddressFormState(
    val name: String = "",
    val phone: String = "",
    val addressLine: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val isDefault: Boolean = false,
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressLineError: String? = null,
    val cityError: String? = null,
    val stateError: String? = null,
    val pincodeError: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressFormScreen(
    navController: NavController,
    addressId: Int? = null,
    addressViewModel: AddressViewModel = hiltViewModel()
) {
    var formState by remember { mutableStateOf(AddressFormState()) }
    val addresses by addressViewModel.addresses.collectAsStateWithLifecycle(initialValue = emptyList())
    val uiState by addressViewModel.uiState.collectAsStateWithLifecycle()
    
    // Load existing address if editing
    LaunchedEffect(addressId, addresses) {
        if (addressId != null) {
            val address = addresses.firstOrNull { it.id == addressId }
            if (address != null) {
                formState = AddressFormState(
                    name = address.name,
                    phone = address.phone,
                    addressLine = address.addressLine,
                    city = address.city,
                    state = address.state,
                    pincode = address.pincode,
                    isDefault = address.isDefault
                )
            }
        }
    }
    
    // Show success message and navigate back
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            navController.popBackStack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(if (addressId == null) "Add New Address" else "Edit Address") 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFDB3022),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Name Field
                AddressTextField(
                    value = formState.name,
                    onValueChange = { 
                        formState = formState.copy(name = it, nameError = null)
                    },
                    label = "Full Name",
                    icon = Icons.Default.Person,
                    error = formState.nameError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                
                // Phone Field
                AddressTextField(
                    value = formState.phone,
                    onValueChange = { 
                        if (it.length <= 10) {
                            formState = formState.copy(phone = it, phoneError = null)
                        }
                    },
                    label = "Phone Number",
                    icon = Icons.Default.Phone,
                    error = formState.phoneError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    prefix = "+91 "
                )
                
                // Address Line Field
                AddressTextField(
                    value = formState.addressLine,
                    onValueChange = { 
                        formState = formState.copy(addressLine = it, addressLineError = null)
                    },
                    label = "House No., Building Name, Street",
                    icon = Icons.Default.Home,
                    error = formState.addressLineError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = false,
                    minLines = 2
                )
                
                // City and State Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AddressTextField(
                        value = formState.city,
                        onValueChange = { 
                            formState = formState.copy(city = it, cityError = null)
                        },
                        label = "City",
                        icon = Icons.Default.LocationCity,
                        error = formState.cityError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.weight(1f)
                    )
                    
                    AddressTextField(
                        value = formState.state,
                        onValueChange = { 
                            formState = formState.copy(state = it, stateError = null)
                        },
                        label = "State",
                        icon = Icons.Default.Map,
                        error = formState.stateError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Pincode Field
                AddressTextField(
                    value = formState.pincode,
                    onValueChange = { 
                        if (it.length <= 6) {
                            formState = formState.copy(pincode = it, pincodeError = null)
                        }
                    },
                    label = "Pincode",
                    icon = Icons.Default.Pin,
                    error = formState.pincodeError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                
                // Set as Default Checkbox
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = formState.isDefault,
                            onCheckedChange = { 
                                formState = formState.copy(isDefault = it)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFFDB3022)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Set as default address",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF222222)
                            )
                            Text(
                                text = "This address will be used for checkout by default",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
                
                // Error Message
                AnimatedVisibility(
                    visible = uiState.error != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = Color(0xFFD32F2F)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.error ?: "",
                                color = Color(0xFFD32F2F),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
            
            // Save Button
            Button(
                onClick = {
                    val validation = validateAddressForm(formState)
                    if (validation.isValid) {
                        val address = SavedAddress(
                            id = addressId ?: 0,
                            userId = "", // Will be set in repository
                            name = formState.name.trim(),
                            phone = formState.phone.trim(),
                            addressLine = formState.addressLine.trim(),
                            city = formState.city.trim(),
                            state = formState.state.trim(),
                            pincode = formState.pincode.trim(),
                            isDefault = formState.isDefault
                        )
                        
                        if (addressId == null) {
                            addressViewModel.saveAddress(address)
                        } else {
                            addressViewModel.updateAddress(address)
                        }
                    } else {
                        formState = validation.formState
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDB3022)
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (addressId == null) "SAVE ADDRESS" else "UPDATE ADDRESS",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AddressTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    error: String?,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (error != null) Color(0xFFD32F2F) else Color(0xFFDB3022)
                )
            },
            prefix = prefix?.let { { Text(it) } },
            isError = error != null,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFDB3022),
                focusedLabelColor = Color(0xFFDB3022),
                cursorColor = Color(0xFFDB3022),
                errorBorderColor = Color(0xFFD32F2F),
                errorLabelColor = Color(0xFFD32F2F)
            ),
            shape = RoundedCornerShape(12.dp)
        )
        
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                text = error ?: "",
                color = Color(0xFFD32F2F),
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val formState: AddressFormState
)

fun validateAddressForm(formState: AddressFormState): ValidationResult {
    var isValid = true
    var updatedState = formState
    
    // Validate name
    if (formState.name.trim().isEmpty()) {
        updatedState = updatedState.copy(nameError = "Name is required")
        isValid = false
    } else if (formState.name.trim().length < 3) {
        updatedState = updatedState.copy(nameError = "Name must be at least 3 characters")
        isValid = false
    }
    
    // Validate phone
    if (formState.phone.trim().isEmpty()) {
        updatedState = updatedState.copy(phoneError = "Phone number is required")
        isValid = false
    } else if (formState.phone.trim().length != 10) {
        updatedState = updatedState.copy(phoneError = "Phone number must be 10 digits")
        isValid = false
    } else if (!formState.phone.trim().all { it.isDigit() }) {
        updatedState = updatedState.copy(phoneError = "Phone number must contain only digits")
        isValid = false
    }
    
    // Validate address line
    if (formState.addressLine.trim().isEmpty()) {
        updatedState = updatedState.copy(addressLineError = "Address is required")
        isValid = false
    } else if (formState.addressLine.trim().length < 10) {
        updatedState = updatedState.copy(addressLineError = "Please enter a complete address")
        isValid = false
    }
    
    // Validate city
    if (formState.city.trim().isEmpty()) {
        updatedState = updatedState.copy(cityError = "City is required")
        isValid = false
    }
    
    // Validate state
    if (formState.state.trim().isEmpty()) {
        updatedState = updatedState.copy(stateError = "State is required")
        isValid = false
    }
    
    // Validate pincode
    if (formState.pincode.trim().isEmpty()) {
        updatedState = updatedState.copy(pincodeError = "Pincode is required")
        isValid = false
    } else if (formState.pincode.trim().length != 6) {
        updatedState = updatedState.copy(pincodeError = "Pincode must be 6 digits")
        isValid = false
    } else if (!formState.pincode.trim().all { it.isDigit() }) {
        updatedState = updatedState.copy(pincodeError = "Pincode must contain only digits")
        isValid = false
    }
    
    return ValidationResult(isValid, updatedState)
}
