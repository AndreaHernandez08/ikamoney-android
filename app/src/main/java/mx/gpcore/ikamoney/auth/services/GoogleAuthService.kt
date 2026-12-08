package mx.gpcore.ikamoney.auth.services

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import mx.gpcore.ikamoney.BuildConfig

/** Resultado de pedir la cuenta de Google en el celular. */
sealed interface ResultadoGoogle {
    data class Token(val idToken: String) : ResultadoGoogle
    data object Cancelado : ResultadoGoogle
    data object NoConfigurado : ResultadoGoogle
    data object SinCuentas : ResultadoGoogle
    data class Error(val detalle: String?) : ResultadoGoogle
}

/**
 * Servicio de terceros (Google Identity): muestra la hoja "Continuar con Google" de Android con
 * Credential Manager y devuelve el ID token firmado por Google. La app NO confía en él por sí misma:
 * lo manda a POST /api/auth/google y el backend lo valida con Google (aud, iss, correo verificado).
 *
 * Requiere GOOGLE_WEB_CLIENT_ID (el "Web client ID" de Google Cloud) en local.properties y un cliente
 * OAuth de tipo Android con el SHA-1 de la llave con que se firma el APK (ver docs/GOOGLE_SIGN_IN.md).
 */
class GoogleAuthService {

    suspend fun obtenerIdToken(contextoActividad: Context): ResultadoGoogle {
        val clienteWeb = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (clienteWeb.isBlank()) return ResultadoGoogle.NoConfigurado

        val opcion = GetSignInWithGoogleOption.Builder(clienteWeb).build()
        val peticion = GetCredentialRequest.Builder().addCredentialOption(opcion).build()

        return try {
            val respuesta = CredentialManager.create(contextoActividad).getCredential(contextoActividad, peticion)
            val credencial = respuesta.credential
            if (credencial is CustomCredential &&
                credencial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                ResultadoGoogle.Token(GoogleIdTokenCredential.createFrom(credencial.data).idToken)
            } else {
                ResultadoGoogle.Error("Credencial inesperada: ${credencial.type}")
            }
        } catch (e: GetCredentialCancellationException) {
            ResultadoGoogle.Cancelado
        } catch (e: NoCredentialException) {
            ResultadoGoogle.SinCuentas
        } catch (e: GetCredentialException) {
            ResultadoGoogle.Error(e.message)
        } catch (e: GoogleIdTokenParsingException) {
            ResultadoGoogle.Error(e.message)
        }
    }
}
