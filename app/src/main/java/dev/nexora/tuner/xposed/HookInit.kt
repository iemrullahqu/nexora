package dev.nexora.tuner.xposed

class HookInit {
    companion object {
        @JvmStatic
        fun init() {
            // Xposed kancaları (Hook'ları) LSPosed framework cihazda yüklediğinde etkinleştirilir.
            // Bu sınıf, xposed_init dosyası tarafından referans gösterilir.
        }
    }
}
