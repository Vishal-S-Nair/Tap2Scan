package com.example.emergencyqr

import android.os.Build
import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import java.security.MessageDigest
import android.view.inputmethod.InputMethodManager
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MedicalFragment : Fragment(R.layout.fragment_medical) {

private var currentSystemId: String = ""

override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    val viewModel = ViewModelProvider(requireActivity()).get(MedicalViewModel::class.java)
    val tvLastUpdated = view.findViewById<TextView>(R.id.tvLastUpdated)

    val spinnerGender = view.findViewById<Spinner>(R.id.spinnerGender)
    val spinnerBlood = view.findViewById<Spinner>(R.id.spinnerBlood)

    val nameEditText = view.findViewById<TextInputEditText>(R.id.name)
    val dobEditText = view.findViewById<TextInputEditText>(R.id.dob)
    val existingDiseasesEditText = view.findViewById<TextInputEditText>(R.id.existingDiseases)
    val chronicConditionsEditText = view.findViewById<TextInputEditText>(R.id.chronicConditions)
    val allergiesEditText = view.findViewById<TextInputEditText>(R.id.allergies)
    val currentMedicationsEditText = view.findViewById<TextInputEditText>(R.id.currentMedications)
    val mentalHealthEditText = view.findViewById<TextInputEditText>(R.id.mentalHealth)
    val disabilityEditText = view.findViewById<TextInputEditText>(R.id.disability)

    val emergencyContact1EditText = view.findViewById<TextInputEditText>(R.id.emergencyContact1)
    val relationship1EditText = view.findViewById<TextInputEditText>(R.id.relationship1)
    val emergencyContact2EditText = view.findViewById<TextInputEditText>(R.id.emergencyContact2)
    val relationship2EditText = view.findViewById<TextInputEditText>(R.id.relationship2)

    val qrImageView = view.findViewById<ImageView>(R.id.qrImageView)
    val qrContainer = view.findViewById<MaterialCardView>(R.id.qrContainer)
    val generateQRButton = view.findViewById<Button>(R.id.generateQrButton)
    val clearQRButton = view.findViewById<Button>(R.id.clearQrButton)
    val saveQrButton = view.findViewById<Button>(R.id.saveQrButton)
    val systemIdText = view.findViewById<TextView>(R.id.systemIdText)



    val genderList = arrayOf("Select Gender", "Male", "Female", "Other")
    spinnerGender.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, genderList)

    val bloodList = arrayOf("Select Blood", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    spinnerBlood.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, bloodList)


    nameEditText.setText(viewModel.name)
    dobEditText.setText(viewModel.dob)
    existingDiseasesEditText.setText(viewModel.diseases)
    chronicConditionsEditText.setText(viewModel.chronic)
    allergiesEditText.setText(viewModel.allergies)
    currentMedicationsEditText.setText(viewModel.medications)
    mentalHealthEditText.setText(viewModel.mental)
    disabilityEditText.setText(viewModel.disability)
    emergencyContact1EditText.setText(viewModel.contact1)
    relationship1EditText.setText(viewModel.relation1)
    emergencyContact2EditText.setText(viewModel.contact2)
    relationship2EditText.setText(viewModel.relation2)
    spinnerGender.setSelection(viewModel.gender)
    spinnerBlood.setSelection(viewModel.blood)


    nameEditText.doOnTextChanged { text, _, _, _ -> viewModel.name = text.toString() }
    dobEditText.doOnTextChanged { text, _, _, _ -> viewModel.dob = text.toString() }
    existingDiseasesEditText.doOnTextChanged { text, _, _, _ -> viewModel.diseases = text.toString() }
    chronicConditionsEditText.doOnTextChanged { text, _, _, _ -> viewModel.chronic = text.toString() }
    allergiesEditText.doOnTextChanged { text, _, _, _ -> viewModel.allergies = text.toString() }
    currentMedicationsEditText.doOnTextChanged { text, _, _, _ -> viewModel.medications = text.toString() }
    mentalHealthEditText.doOnTextChanged { text, _, _, _ -> viewModel.mental = text.toString() }
    disabilityEditText.doOnTextChanged { text, _, _, _ -> viewModel.disability = text.toString() }
    emergencyContact1EditText.doOnTextChanged { text, _, _, _ -> viewModel.contact1 = text.toString() }
    relationship1EditText.doOnTextChanged { text, _, _, _ -> viewModel.relation1 = text.toString() }
    emergencyContact2EditText.doOnTextChanged { text, _, _, _ -> viewModel.contact2 = text.toString() }
    relationship2EditText.doOnTextChanged { text, _, _, _ -> viewModel.relation2 = text.toString() }

    spinnerGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) { viewModel.gender = position }
        override fun onNothingSelected(parent: AdapterView<*>) {}
    }

    spinnerBlood.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) { viewModel.blood = position }
        override fun onNothingSelected(parent: AdapterView<*>) {}
    }

    qrContainer.visibility = View.GONE


    dobEditText.apply {
        isFocusable = false
        isClickable = true
        keyListener = null
    }


    dobEditText.setOnClickListener {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            dobEditText.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }


    viewModel.lastRecordJson?.let { json ->
        qrImageView.setImageBitmap(generateQrCodeBitmap(json))
        qrContainer.visibility = View.VISIBLE
        systemIdText.text = viewModel.lastSystemId
        systemIdText.visibility = View.VISIBLE
        currentSystemId = viewModel.lastSystemId ?: ""
        viewModel.lastUpdatedTime?.let {
            tvLastUpdated.text = "Last updated: ${formatTime(it)}"
        }
    }


    systemIdText.setOnLongClickListener {
        if (currentSystemId.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("System ID", currentSystemId)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "System ID copied!", Toast.LENGTH_SHORT).show()
        }
        true
    }

    generateQRButton.setOnClickListener {
        val imm = requireContext().getSystemService(InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(requireView().windowToken, 0)
        val fields = listOf(
            nameEditText, dobEditText, existingDiseasesEditText, chronicConditionsEditText,
            allergiesEditText, currentMedicationsEditText, mentalHealthEditText, disabilityEditText,
            emergencyContact1EditText, emergencyContact2EditText, relationship1EditText, relationship2EditText
        )

        var valid = true
        fields.forEach { it.error = null }
        fields.forEach { if (it.text.toString().trim().isEmpty()) { it.error = "Required"; valid = false } }
        if (spinnerGender.selectedItem.toString() == "Select Gender") { (spinnerGender.selectedView as? TextView)?.error = "Required"; valid = false }
        if (spinnerBlood.selectedItem.toString() == "Select Blood") { (spinnerBlood.selectedView as? TextView)?.error = "Required"; valid = false }
        val phone1 = emergencyContact1EditText.text.toString().trim()
        val phone2 = emergencyContact2EditText.text.toString().trim()
        if (!phone1.matches(Regex("^\\d{10,15}$"))) { emergencyContact1EditText.error = "Invalid phone"; valid = false }
        if (!phone2.matches(Regex("^\\d{10,15}$"))) { emergencyContact2EditText.error = "Invalid phone"; valid = false }
        if (!valid) { Toast.makeText(requireContext(), "Fill all details", Toast.LENGTH_SHORT).show(); return@setOnClickListener }

        lifecycleScope.launch {
            delay(200)

            val inputString = nameEditText.text.toString().trim() +
                    dobEditText.text.toString().trim() +
                    spinnerGender.selectedItem.toString() +
                    spinnerBlood.selectedItem.toString() +
                    existingDiseasesEditText.text.toString().trim() +
                    chronicConditionsEditText.text.toString().trim() +
                    allergiesEditText.text.toString().trim() +
                    currentMedicationsEditText.text.toString().trim() +
                    mentalHealthEditText.text.toString().trim() +
                    disabilityEditText.text.toString().trim() +
                    phone1 + phone2 +
                    relationship1EditText.text.toString().trim() +
                    relationship2EditText.text.toString().trim()

            val systemId = "MED-" + sha256(inputString).take(8)
            currentSystemId = systemId

            val record = MedicalRecord(
                patientId = systemId,
                name = nameEditText.text.toString().trim(),
                dateOfBirth = dobEditText.text.toString().trim(),
                gender = spinnerGender.selectedItem.toString(),
                bloodGroup = spinnerBlood.selectedItem.toString(),
                existingDiseases = existingDiseasesEditText.text.toString().trim(),
                chronicConditions = chronicConditionsEditText.text.toString().trim(),
                allergies = allergiesEditText.text.toString().trim(),
                currentMedications = currentMedicationsEditText.text.toString().trim(),
                mentalHealth = mentalHealthEditText.text.toString().trim(),
                disability = disabilityEditText.text.toString().trim(),
                emergencyContact1 = phone1,
                relationship1 = relationship1EditText.text.toString().trim(),
                emergencyContact2 = phone2,
                relationship2 = relationship2EditText.text.toString().trim()
            )
            val tvDiseases = view.findViewById<TextView>(R.id.existingDiseases)
            val tvChronic = view.findViewById<TextView>(R.id.chronicConditions)
            val tvAllergies = view.findViewById<TextView>(R.id.allergies)
            val tvMedications = view.findViewById<TextView>(R.id.currentMedications)
            val tvMental = view.findViewById<TextView>(R.id.mentalHealth)
            val tvDisability = view.findViewById<TextView>(R.id.disability)

            tvDiseases.text = if (record.existingDiseases.isEmpty()) "Not Set" else record.existingDiseases
            tvChronic.text = if (record.chronicConditions.isEmpty()) "Not Set" else record.chronicConditions
            tvAllergies.text = if (record.allergies.isEmpty()) "Not Set" else record.allergies
            tvMedications.text = if (record.currentMedications.isEmpty()) "Not Set" else record.currentMedications
            tvMental.text = if (record.mentalHealth.isEmpty()) "Not Set" else record.mentalHealth
            tvDisability.text = if (record.disability.isEmpty()) "Not Set" else record.disability

            val sharedPref = requireContext().getSharedPreferences("medical_data", Context.MODE_PRIVATE)
            sharedPref.edit().putString(record.patientId, Gson().toJson(record)).apply()

            viewModel.lastRecordJson = Gson().toJson(record)
            viewModel.lastSystemId = systemId

            qrImageView.setImageBitmap(generateQrCodeBitmap(viewModel.lastRecordJson!!))
            qrContainer.visibility = View.VISIBLE
            systemIdText.text = systemId
            systemIdText.visibility = View.VISIBLE

            val scrollView = view.findViewById<ScrollView>(R.id.scrollView)
            scrollView.post { scrollView.smoothScrollTo(0, scrollView.getChildAt(0).height) }

            val timestamp = System.currentTimeMillis()
            viewModel.lastUpdatedTime = timestamp
            tvLastUpdated.text = "Last updated: ${formatTime(timestamp)}"
            Toast.makeText(requireContext(), "QR Generated ✅", Toast.LENGTH_SHORT).show()
        }
    }

    clearQRButton.setOnClickListener {
        qrImageView.setImageBitmap(null)
        qrContainer.visibility = View.GONE
        systemIdText.visibility = View.GONE
        currentSystemId = ""
        viewModel.lastRecordJson = null
        viewModel.lastSystemId = null
        tvLastUpdated.text = ""
        viewModel.lastUpdatedTime = null

    }

    saveQrButton.setOnClickListener {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1001)
                return@setOnClickListener
            }
        }

        val drawable = qrImageView.drawable
        if (drawable == null) {
            Toast.makeText(requireContext(), "Generate QR first!", Toast.LENGTH_SHORT).show()
            return@setOnClickListener
        }

        val bitmap = (drawable as android.graphics.drawable.BitmapDrawable).bitmap
        val filename = "QR_${System.currentTimeMillis()}.png"

        try {
            val fos: java.io.OutputStream
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = requireContext().contentResolver
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/EmergencyQR")
                }

                val imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                if (imageUri == null) throw Exception("Failed to create MediaStore entry")
                fos = resolver.openOutputStream(imageUri)!!
            } else {
                val imagesDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES).toString()
                val folder = java.io.File(imagesDir, "EmergencyQR")
                if (!folder.exists()) folder.mkdirs()
                val file = java.io.File(folder, filename)
                fos = java.io.FileOutputStream(file)

                val intent = android.content.Intent(android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                intent.data = android.net.Uri.fromFile(file)
                requireContext().sendBroadcast(intent)
            }

            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
            fos.close()
            Toast.makeText(requireContext(), "QR saved to gallery ✅", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Failed to save QR ❌", Toast.LENGTH_SHORT).show()
        }
    }

    fieldsCleanup(
        nameEditText, dobEditText, existingDiseasesEditText, chronicConditionsEditText,
        allergiesEditText, currentMedicationsEditText, mentalHealthEditText, disabilityEditText,
        emergencyContact1EditText, emergencyContact2EditText,
        relationship1EditText, relationship2EditText
    )
}


override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    if (requestCode == 1001 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        view?.findViewById<Button>(R.id.saveQrButton)?.performClick()
    } else {
        Toast.makeText(requireContext(), "Permission denied! Cannot save QR.", Toast.LENGTH_SHORT).show()
    }
}

private fun fieldsCleanup(vararg fields: TextInputEditText) {
    fields.forEach {
        it.doOnTextChanged { text, _, _, _ -> if (!text.isNullOrEmpty()) it.error = null }
    }
}

private fun generateQrCodeBitmap(data: String): Bitmap {
    val size = 500
    val bits = QRCodeWriter().encode(data, BarcodeFormat.QR_CODE, size, size)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
    for (x in 0 until size) for (y in 0 until size) bitmap.setPixel(x, y, if (bits[x, y]) Color.BLACK else Color.WHITE)
    return bitmap
}

private fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun sha256(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}
}