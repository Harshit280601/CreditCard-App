package com.example.creditcardmanager.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Form state is local; on save we encrypt and write to Room. Network is detected from first digits.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    onBack: () -> Unit
) {
    val vm: AddEditCardViewModel = viewModel()
    val saveSuccess by vm.saveSuccess.collectAsState(initial = false)
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) onBack()
    }

    var number by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Add card") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Card number: max 19 digits (Visa/Mastercard/RuPay etc.), shown in groups of 4 with spaces.
            OutlinedTextField(
                value = number,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(19)
                    number = digits.chunked(4).joinToString(" ")
                },
                label = { Text("Card number") },
                placeholder = { Text("____ ____ ____ ____ ___") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Expiry: MM/YY (4 digits). Auto-insert "/" after month.
            OutlinedTextField(
                value = expiry,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(4)
                    expiry = when {
                        digits.length <= 2 -> digits
                        else -> "${digits.take(2)}/${digits.drop(2)}"
                    }
                },
                label = { Text("Expiry (MM/YY)") },
                placeholder = { Text("MM/YY") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            // CVV: 3 or 4 digits (3 for Amex, 4 for most others).
            OutlinedTextField(
                value = cvv,
                onValueChange = {
                    if (it.length <= 4 && it.all { c -> c.isDigit() }) cvv = it
                },
                label = { Text("CVV") },
                placeholder = { Text("•••") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = holderName,
                onValueChange = { holderName = it },
                label = { Text("Cardholder name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("Bank (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname (optional)") },
                placeholder = { Text("e.g. Personal, Travel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            error?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = msg, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(
                onClick = {
                    error = vm.saveCard(
                        number = number,
                        expiry = expiry,
                        cvv = cvv,
                        holderName = holderName,
                        bankName = bankName.takeIf { it.isNotBlank() },
                        nickname = nickname.takeIf { it.isNotBlank() }
                    )
                }
            ) {
                Text("Save card", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
