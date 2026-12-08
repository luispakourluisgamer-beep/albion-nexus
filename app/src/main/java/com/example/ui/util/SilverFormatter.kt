package com.example.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SilverFormatter {
  private val ptBrLocale = Locale("pt", "BR")
  private val integerFormat = NumberFormat.getIntegerInstance(ptBrLocale)

  fun formatSilver(amount: Long): String = integerFormat.format(amount)

  fun formatSilverWithUnit(amount: Long): String = "${integerFormat.format(amount)} prata"

  fun formatCompactSilver(amount: Long): String {
    val abs = kotlin.math.abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
      abs >= 1_000_000L -> String.format(ptBrLocale, "%s%.2fM", sign, abs / 1_000_000.0)
      abs >= 10_000L -> String.format(ptBrLocale, "%s%.1fk", sign, abs / 1_000.0)
      else -> integerFormat.format(amount)
    }
  }

  fun formatPercent(value: Double): String =
    String.format(ptBrLocale, "%.1f%%", value)

  fun formatSignedPercent(value: Double): String {
    val prefix = if (value > 0.0) "+" else ""
    return "$prefix${String.format(ptBrLocale, "%.1f%%", value)}"
  }

  fun formatAgeMinutes(ageMinutes: Long?): String = when {
    ageMinutes == null -> "Sem registro"
    ageMinutes < 1L -> "Agora mesmo"
    ageMinutes < 60L -> "há ${ageMinutes} min"
    ageMinutes < 1440L -> {
      val hours = ageMinutes / 60L
      "há ${hours} h"
    }
    else -> {
      val days = ageMinutes / 1440L
      if (days == 1L) "há 1 dia" else "há $days dias"
    }
  }

  fun formatClockTime(millis: Long): String {
    val sdf = SimpleDateFormat("HH:mm:ss", ptBrLocale)
    return sdf.format(Date(millis))
  }

  fun formatDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", ptBrLocale)
    return sdf.format(Date(millis))
  }

  fun formatShortDateTime(millis: Long?): String? {
    if (millis == null) return null
    val sdf = SimpleDateFormat("dd/MM HH:mm", ptBrLocale)
    return sdf.format(Date(millis))
  }

  fun formatAgeWithDateTime(ageMinutes: Long?, updatedAtMillis: Long?): String {
    val age = formatAgeMinutes(ageMinutes)
    val dt = formatShortDateTime(updatedAtMillis)
    return if (dt != null) "$dt ($age)" else age
  }
}
