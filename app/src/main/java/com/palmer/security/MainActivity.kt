package com.palmer.security

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowInsets
import android.widget.*
import java.security.MessageDigest

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("palmer_local", Context.MODE_PRIVATE) }
    private val handler = Handler(Looper.getMainLooper())
    private var lastTouch = System.currentTimeMillis()
    private var locked = false
    private lateinit var root: LinearLayout
    private val idleCheck = object : Runnable {
        override fun run() {
            if (prefs.getBoolean("logged", false) && !locked &&
                System.currentTimeMillis() - lastTouch >= 5 * 60 * 1000L) {
                locked = true
                showLock()
            }
            handler.postDelayed(this, 15000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
        handler.postDelayed(idleCheck, 15000)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) lastTouch = System.currentTimeMillis()
        return super.dispatchTouchEvent(ev)
    }

    private fun base(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(12, 20, 35))
        }
        val scroller = ScrollView(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            scroller.setOnApplyWindowInsetsListener { view, insets ->
                val systemBars = insets.getInsets(WindowInsets.Type.systemBars())
                view.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
                )
                insets
            }
        }
        scroller.addView(root)
        setContentView(scroller)
        val heading = TextView(this).apply {
            text = title
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 24)
        }
        root.addView(heading)
    }

    private fun text(s: String, size: Float = 15f) {
        root.addView(TextView(this).apply {
            text = s; textSize = size; setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 12)
        })
    }

    private fun field(hint: String, secret: Boolean = false): EditText {
        val e = EditText(this).apply {
            this.hint = hint
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(true)
            setPadding(14, 10, 14, 10)
            setBackgroundColor(Color.rgb( thirty(), 42, 58))
        }
        if (secret) e.inputType = 129
        root.addView(e, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 })
        return e
    }

    private fun thirty() = 30

    private fun button(label: String, action: () -> Unit) {
        root.addView(Button(this).apply { text = label; setOnClickListener { action() } },
            LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
    }

    private fun showHome() {
        base("PALMER SECURITY")
        text("Protection • Comptes • Coffre-fort", 16f)
        text("Version de démonstration Android")
        if (prefs.getBoolean("logged", false)) {
            button("Ouvrir le tableau de bord") { showDashboard() }
            button("Se déconnecter") { prefs.edit().putBoolean("logged", false).apply(); showHome() }
        } else {
            button("Créer le premier compte administrateur") { showRegister() }
            button("Se connecter") { showLogin() }
        }
        text("Important : cette version bêta stocke les comptes localement sur ce téléphone. Elle ne fournit pas encore de serveur partagé, de récupération SMS/e-mail ni d'antivirus.")
    }

    private fun showRegister() {
        base("Créer un compte")
        val name = field("Nom complet")
        val email = field("Adresse e-mail")
        val phone = field("Téléphone")
        val pass = field("Créer un mot de passe", true)
        val confirm = field("Confirmer le mot de passe", true)
        button("Créer le compte") {
            val n = name.text.toString().trim()
            val p = pass.text.toString()
            if (n.isBlank() || email.text.isBlank() || p.length < 8 || p != confirm.text.toString()) {
                toast("Vérifie les champs. Mot de passe : 8 caractères minimum.")
            } else if (prefs.contains("password_hash")) {
                toast("Un compte existe déjà sur cet appareil. Utilise la connexion.")
            } else {
                prefs.edit().putString("admin_name", n).putString("admin_email", email.text.toString())
                    .putString("admin_phone", phone.text.toString())
                    .putString("password_hash", hash(p)).putBoolean("logged", true).apply()
                showDashboard()
            }
        }
        button("Retour") { showHome() }
    }

    private fun showLogin() {
        base("Connexion")
        val email = field("Adresse e-mail")
        val pass = field("Mot de passe", true)
        button("Se connecter") {
            if (email.text.toString() == prefs.getString("admin_email", "") &&
                hash(pass.text.toString()) == prefs.getString("password_hash", "")) {
                prefs.edit().putBoolean("logged", true).apply()
                locked = false; lastTouch = System.currentTimeMillis(); showDashboard()
            } else toast("Identifiants incorrects.")
        }
        button("Retour") { showHome() }
    }

    private fun showDashboard() {
        locked = false
        base("Tableau de bord")
        text("Bienvenue, " + prefs.getString("admin_name", "Administrateur"), 19f)
        text("Administrateur local • PALMER SECURITY")
        button("Coffre-fort : sélectionner un fichier") {
            toast("Le coffre-fort chiffré n'est pas encore activé dans cette version bêta.")
        }
        button("Gestion des comptes") {
            toast("La gestion multi-utilisateur avec validation serveur sera ajoutée dans une prochaine version.")
        }
        button("Verrouiller maintenant") { locked = true; showLock() }
        button("Se déconnecter") { prefs.edit().putBoolean("logged", false).apply(); showHome() }
        text("Sécurité : verrouillage automatique après 5 minutes d'inactivité lorsque l'application est ouverte.")
        text("Cette version n'est pas un antivirus et ne détecte pas les logiciels malveillants.")
    }

    private fun showLock() {
        base("Application verrouillée")
        text("Session verrouillée après inactivité.")
        val pass = field("Mot de passe", true)
        button("Déverrouiller") {
            if (hash(pass.text.toString()) == prefs.getString("password_hash", "")) {
                locked = false; lastTouch = System.currentTimeMillis(); showDashboard()
            } else toast("Mot de passe incorrect.")
        }
        button("Retour à l'accueil") {
            locked = false
            prefs.edit().putBoolean("logged", false).apply()
            showHome()
        }
    }

    private fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
