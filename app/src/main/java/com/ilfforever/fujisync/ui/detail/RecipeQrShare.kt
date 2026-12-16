package com.ilfforever.fujisync.ui.detail

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.ilfforever.fujisync.data.qr.RecipeQr
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import java.io.File

/** Builds the recipe share card (QR plus the first reference photo) and opens the share sheet. */
internal fun shareRecipeQr(context: Context, recipe: RecipeUiModel, qrBitmap: Bitmap) {
    val referenceBitmap = decodeShareReferenceBitmap(context, recipe.referenceImageUris.firstOrNull())
    // Generate QR at card size (280px) so it draws 1:1 on the card with no scaling distortion.
    val cardQr = RecipeQr.createBitmap(RecipeQr.encode(recipe), 280)
    val card = createRecipeShareCard(recipe, cardQr, referenceBitmap)
    cardQr.recycle()
    referenceBitmap?.recycle()
    val dir = File(context.cacheDir, "qr_codes").also { it.mkdirs() }
    val safeName = recipe.name
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
        .ifBlank { "recipe" }
    val file = File(dir, "$safeName.png")
    file.outputStream().use { output ->
        card.compress(Bitmap.CompressFormat.PNG, 100, output)
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, recipe.name)
        putExtra(Intent.EXTRA_TEXT, "FujiSync recipe: ${recipe.name}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, null))
}
