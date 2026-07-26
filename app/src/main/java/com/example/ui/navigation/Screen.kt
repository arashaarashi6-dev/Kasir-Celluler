package com.example.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Login : Screen("login", "Login")
    object Dashboard : Screen("dashboard", "Dashboard")
    object Pos : Screen("pos", "Kasir POS")
    object Products : Screen("products", "Produk")
    object Categories : Screen("categories", "Kategori")
    object Customers : Screen("customers", "Pelanggan")
    object Suppliers : Screen("suppliers", "Supplier")
    object Stock : Screen("stock", "Manajemen Stok")
    object Expenses : Screen("expenses", "Pengeluaran")
    object Reports : Screen("reports", "Laporan Keuangan")
    object History : Screen("history", "Riwayat Transaksi")
    object Printer : Screen("printer", "Printer Thermal")
    object Settings : Screen("settings", "Pengaturan")
    object AuditLog : Screen("audit_log", "Audit Log Aktivitas")
    object SyncStatus : Screen("sync_status", "Status Sync & Offline")
    object Backup : Screen("backup", "Backup & Restore Data")
    object Onboarding : Screen("onboarding", "Onboarding Pengguna")
    object Tutorial : Screen("tutorial", "Panduan & Tutorial")
    object Splash : Screen("splash", "Splash Screen")
}
