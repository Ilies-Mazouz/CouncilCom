package org.example.project

// Turns epoch millis into a readable date. "expect" = only the signature here;
// every platform gives its own "actual" implementation (desktop: java.time).
expect fun formatDate(epochMillis: Long): String
