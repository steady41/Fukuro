package org.koitharu.kotatsu.settings.protect

import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.CompoundButton
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.R as appcompatR
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.ui.BaseActivity
import org.koitharu.kotatsu.core.ui.util.DefaultTextWatcher
import org.koitharu.kotatsu.core.util.ext.consumeAllSystemBarsInsets
import org.koitharu.kotatsu.core.util.ext.getThemeColor
import org.koitharu.kotatsu.core.util.ext.isNightMode
import org.koitharu.kotatsu.core.util.ext.observe
import org.koitharu.kotatsu.core.util.ext.observeEvent
import org.koitharu.kotatsu.core.util.ext.systemBarsInsets
import org.koitharu.kotatsu.databinding.ActivitySetupProtectBinding
import com.google.android.material.R as materialR

private const val MIN_PASSWORD_LENGTH = 4

@AndroidEntryPoint
class ProtectSetupActivity :
	BaseActivity<ActivitySetupProtectBinding>(),
	DefaultTextWatcher,
	View.OnClickListener,
	TextView.OnEditorActionListener,
	CompoundButton.OnCheckedChangeListener {

	private val viewModel by viewModels<ProtectSetupViewModel>()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
		setContentView(ActivitySetupProtectBinding.inflate(layoutInflater))
		viewBinding.editPassword.addTextChangedListener(this)
		viewBinding.editPassword.setOnEditorActionListener(this)
		viewBinding.buttonNext.setOnClickListener(this)
		viewBinding.buttonCancel.setOnClickListener(this)

		viewBinding.switchBiometric.isChecked = viewModel.isBiometricEnabled
		viewBinding.switchBiometric.setOnCheckedChangeListener(this)
		viewBinding.composeHint.setContent {
			FukuroTheme {
				Text(
					text = stringResource(R.string.protect_application_summary),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					textAlign = TextAlign.Center,
					modifier = Modifier.fillMaxWidth(),
				)
			}
		}

		viewModel.isSecondStep.observe(this, this::onStepChanged)
		viewModel.onPasswordSet.observeEvent(this) {
			finishAfterTransition()
		}
		viewModel.onPasswordMismatch.observeEvent(this) {
			viewBinding.editPassword.error = getString(R.string.passwords_mismatch)
		}
		viewModel.onClearText.observeEvent(this) {
			viewBinding.editPassword.text?.clear()
		}
	}

	override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
		val barsInsets = insets.systemBarsInsets
		val basePadding = resources.getDimensionPixelOffset(R.dimen.screen_padding)
		viewBinding.root.setPadding(
			barsInsets.left + basePadding,
			barsInsets.top + basePadding,
			barsInsets.right + basePadding,
			barsInsets.bottom + basePadding,
		)
		return insets.consumeAllSystemBarsInsets()
	}

	override fun onClick(v: View) {
		when (v.id) {
			R.id.button_cancel -> finish()
			R.id.button_next -> viewModel.onNextClick(
				password = viewBinding.editPassword.text?.toString() ?: return,
			)
		}
	}

	override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
		viewModel.setBiometricEnabled(isChecked)
	}

	override fun onEditorAction(v: TextView?, actionId: Int, event: KeyEvent?): Boolean {
		return if (actionId == EditorInfo.IME_ACTION_DONE && viewBinding.buttonNext.isEnabled) {
			viewBinding.buttonNext.performClick()
			true
		} else {
			false
		}
	}

	override fun afterTextChanged(s: Editable?) {
		viewBinding.editPassword.error = null
		val isEnoughLength = (s?.length ?: 0) >= MIN_PASSWORD_LENGTH
		viewBinding.buttonNext.isEnabled = isEnoughLength
		viewBinding.layoutPassword.isHelperTextEnabled =
			!isEnoughLength || viewModel.isSecondStep.value == true
	}

	private fun onStepChanged(isSecondStep: Boolean) {
		viewBinding.buttonCancel.isGone = isSecondStep
		viewBinding.switchBiometric.isVisible = isSecondStep && isBiometricAvailable()
		if (isSecondStep) {
			viewBinding.layoutPassword.helperText = getString(R.string.repeat_password)
			viewBinding.buttonNext.setText(R.string.confirm)
		} else {
			viewBinding.layoutPassword.helperText = getString(R.string.password_length_hint)
			viewBinding.buttonNext.setText(R.string.next)
		}
	}

	private fun isBiometricAvailable(): Boolean {
		return packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
	}
}

@Composable
private fun FukuroTheme(content: @Composable () -> Unit) {
	val context = LocalContext.current
	val baseScheme = if (context.resources.isNightMode) darkColorScheme() else lightColorScheme()
	MaterialTheme(
		colorScheme = baseScheme.copy(
			primary = context.themeColor(appcompatR.attr.colorPrimary),
			onPrimary = context.themeColor(materialR.attr.colorOnPrimary),
			primaryContainer = context.themeColor(materialR.attr.colorPrimaryContainer),
			onPrimaryContainer = context.themeColor(materialR.attr.colorOnPrimaryContainer),
			secondary = context.themeColor(materialR.attr.colorSecondary),
			onSecondary = context.themeColor(materialR.attr.colorOnSecondary),
			secondaryContainer = context.themeColor(materialR.attr.colorSecondaryContainer),
			onSecondaryContainer = context.themeColor(materialR.attr.colorOnSecondaryContainer),
			tertiary = context.themeColor(materialR.attr.colorTertiary),
			onTertiary = context.themeColor(materialR.attr.colorOnTertiary),
			background = context.themeColor(materialR.attr.colorSurface),
			onBackground = context.themeColor(materialR.attr.colorOnSurface),
			surface = context.themeColor(materialR.attr.colorSurface),
			onSurface = context.themeColor(materialR.attr.colorOnSurface),
			surfaceVariant = context.themeColor(materialR.attr.colorSurfaceVariant),
			onSurfaceVariant = context.themeColor(materialR.attr.colorOnSurfaceVariant),
			outline = context.themeColor(materialR.attr.colorOutline),
			error = context.themeColor(appcompatR.attr.colorError),
			onError = context.themeColor(materialR.attr.colorOnError),
		),
		content = content,
	)
}

private fun android.content.Context.themeColor(attr: Int): Color = Color(getThemeColor(attr))
