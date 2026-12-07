package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

private enum class ThemeChoice {
    SYSTEM, LIGHT, DARK
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeChoice by remember { mutableStateOf(ThemeChoice.SYSTEM) }
            val darkTheme = when (themeChoice) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }

            val colorScheme = if (darkTheme) {
                darkColorScheme(
                    background = Color(0xFF0E1116),
                    surface = Color(0xFF171C24),
                    onBackground = Color(0xFFF3F4F6),
                    onSurface = Color(0xFFF3F4F6),
                    primary = Color(0xFFFF8A00),
                    onPrimary = Color.White,
                    secondary = Color(0xFF262D38),
                    onSecondary = Color(0xFFF3F4F6),
                    tertiary = Color(0xFF343D4B),
                    onTertiary = Color(0xFFFFFFFF)
                )
            } else {
                lightColorScheme(
                    background = Color(0xFFF6F7F9),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF111827),
                    onSurface = Color(0xFF111827),
                    primary = Color(0xFFFF7A00),
                    onPrimary = Color.White,
                    secondary = Color(0xFFE5E7EB),
                    onSecondary = Color(0xFF111827),
                    tertiary = Color(0xFFD1D5DB),
                    onTertiary = Color(0xFF111827)
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorApp(
                        themeChoice = themeChoice,
                        onCycleTheme = {
                            themeChoice = when (themeChoice) {
                                ThemeChoice.SYSTEM -> ThemeChoice.DARK
                                ThemeChoice.DARK -> ThemeChoice.LIGHT
                                ThemeChoice.LIGHT -> ThemeChoice.SYSTEM
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorApp(
    themeChoice: ThemeChoice,
    onCycleTheme: () -> Unit
) {
    var currentInput by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<BigDecimal?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var resetNextInput by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }

    fun formatNumber(value: BigDecimal): String {
        val stripped = try {
            value.stripTrailingZeros()
        } catch (_: ArithmeticException) {
            value
        }
        val plain = if (stripped.abs() >= BigDecimal("1E12") ||
            (stripped.compareTo(BigDecimal.ZERO) != 0 && stripped.abs() < BigDecimal("1E-7"))
        ) {
            stripped.toEngineeringString()
        } else {
            stripped.toPlainString()
        }
        return if (plain == "-0") "0" else plain
    }

    fun calculate(a: BigDecimal, b: BigDecimal, op: String): Result<BigDecimal> {
        return try {
            val mc = MathContext(12, RoundingMode.HALF_UP)
            val res = when (op) {
                "+" -> a.add(b, mc)
                "-" -> a.subtract(b, mc)
                "×" -> a.multiply(b, mc)
                "÷" -> {
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        return Result.failure(ArithmeticException("Ділення на нуль"))
                    }
                    a.divide(b, 10, RoundingMode.HALF_UP)
                }
                else -> b
            }
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun clearAll() {
        currentInput = "0"
        firstOperand = null
        pendingOperator = null
        resetNextInput = false
        errorMessage = null
    }

    fun onDigit(digit: String) {
        if (errorMessage != null) clearAll()
        if (resetNextInput || currentInput == "0") {
            currentInput = digit
            resetNextInput = false
        } else if (currentInput.length < 15) {
            currentInput += digit
        }
    }

    fun onDecimal() {
        if (errorMessage != null) clearAll()
        if (resetNextInput) {
            currentInput = "0."
            resetNextInput = false
            return
        }
        if (!currentInput.contains(".")) {
            currentInput += "."
        }
    }

    fun onToggleSign() {
        if (errorMessage != null) return
        if (currentInput == "0" || currentInput == "0.") return
        currentInput = if (currentInput.startsWith("-")) {
            currentInput.removePrefix("-")
        } else {
            "-$currentInput"
        }
    }

    fun onPercent() {
        if (errorMessage != null) return
        val num = currentInput.toBigDecimalOrNull() ?: return
        val percentVal = if (firstOperand != null && pendingOperator != null) {
            firstOperand!!.multiply(num).divide(BigDecimal(100), 10, RoundingMode.HALF_UP)
        } else {
            num.divide(BigDecimal(100), 10, RoundingMode.HALF_UP)
        }
        currentInput = formatNumber(percentVal)
        resetNextInput = true
    }

    fun onBackspace() {
        if (errorMessage != null) {
            clearAll()
            return
        }
        if (resetNextInput) return
        currentInput = if (currentInput.length > 1) {
            val trimmed = currentInput.dropLast(1)
            if (trimmed == "-") "0" else trimmed
        } else {
            "0"
        }
    }

    fun onOperator(op: String) {
        if (errorMessage != null) return
        val currentNum = currentInput.toBigDecimalOrNull() ?: return
        if (firstOperand != null && pendingOperator != null && !resetNextInput) {
            val calc = calculate(firstOperand!!, currentNum, pendingOperator!!)
            calc.onSuccess { res ->
                val formatted = formatNumber(res)
                firstOperand = res
                currentInput = formatted
            }.onFailure {
                errorMessage = it.message ?: "Помилка"
                firstOperand = null
                pendingOperator = null
            }
        } else if (errorMessage == null) {
            firstOperand = currentNum
        }
        if (errorMessage == null) {
            pendingOperator = op
            resetNextInput = true
        }
    }

    fun onEquals() {
        if (errorMessage != null) {
            clearAll()
            return
        }
        val a = firstOperand ?: return
        val op = pendingOperator ?: return
        val b = currentInput.toBigDecimalOrNull() ?: return
        val calc = calculate(a, b, op)
        calc.onSuccess { res ->
            val formattedResult = formatNumber(res)
            val entry = "${formatNumber(a)} $op ${formatNumber(b)} = $formattedResult"
            history.add(0, entry)
            currentInput = formattedResult
            firstOperand = null
            pendingOperator = null
            resetNextInput = true
        }.onFailure {
            errorMessage = it.message ?: "Помилка"
            firstOperand = null
            pendingOperator = null
            resetNextInput = true
        }
    }

    val livePreview: String? = remember(currentInput, firstOperand, pendingOperator, resetNextInput, errorMessage) {
        if (errorMessage != null || firstOperand == null || pendingOperator == null || resetNextInput) {
            null
        } else {
            val b = currentInput.toBigDecimalOrNull()
            if (b != null) {
                calculate(firstOperand!!, b, pendingOperator!!).getOrNull()?.let { "= ${formatNumber(it)}" }
            } else {
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val themeLabel = when (themeChoice) {
                ThemeChoice.SYSTEM -> "Тема: Авто"
                ThemeChoice.DARK -> "Тема: Темна"
                ThemeChoice.LIGHT -> "Тема: Світла"
            }
            TextButton(onClick = onCycleTheme) {
                Text(themeLabel, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
            }

            TextButton(onClick = { showHistory = !showHistory }) {
                Text(
                    if (showHistory) "Калькулятор" else "Історія (${history.size})",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (showHistory) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Історія обчислень",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = { history.clear() }) {
                        Text("Очистити", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Історія поки порожня",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(history) { _, item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val resultPart = item.substringAfter("= ", "").trim()
                                    if (resultPart.isNotEmpty()) {
                                        currentInput = resultPart
                                        errorMessage = null
                                        resetNextInput = true
                                        showHistory = false
                                    }
                                },
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = item,
                                modifier = Modifier.padding(14.dp),
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                val expressionText = if (firstOperand != null && pendingOperator != null) {
                    "${formatNumber(firstOperand!!)} $pendingOperator"
                } else {
                    ""
                }
                if (expressionText.isNotEmpty()) {
                    Text(
                        text = expressionText,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = errorMessage ?: currentInput,
                    fontSize = if ((errorMessage ?: currentInput).length > 10) 40.sp else 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (errorMessage != null) Color(0xFFEF4444) else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )

                if (livePreview != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = livePreview,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val rows = listOf(
                listOf("AC", "±", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("⌫", "0", ".", "=")
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { label ->
                            val isOperator = label in listOf("÷", "×", "-", "+", "=")
                            val isAction = label in listOf("AC", "±", "%", "⌫")
                            val bgColor = when {
                                isOperator -> MaterialTheme.colorScheme.primary
                                isAction -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.secondary
                            }
                            val textColor = when {
                                isOperator -> MaterialTheme.colorScheme.onPrimary
                                isAction -> MaterialTheme.colorScheme.onTertiary
                                else -> MaterialTheme.colorScheme.onSecondary
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                                    .clip(CircleShape)
                                    .background(bgColor)
                                    .clickable {
                                        when (label) {
                                            "AC" -> clearAll()
                                            "±" -> onToggleSign()
                                            "%" -> onPercent()
                                            "⌫" -> onBackspace()
                                            "." -> onDecimal()
                                            "=" -> onEquals()
                                            "+", "-", "×", "÷" -> onOperator(label)
                                            else -> onDigit(label)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
