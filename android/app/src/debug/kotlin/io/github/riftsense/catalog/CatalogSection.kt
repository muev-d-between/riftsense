package io.github.riftsense.catalog

import androidx.annotation.StringRes
import io.github.riftsense.R

enum class CatalogSection(
    @StringRes val labelRes: Int,
    @StringRes val titleRes: Int,
) {
    Foundations(R.string.catalog_section_foundations, R.string.catalog_foundations_title),
    Actions(R.string.catalog_section_actions, R.string.catalog_actions_title),
    Inputs(R.string.catalog_section_inputs, R.string.catalog_inputs_title),
    DataDisplay(R.string.catalog_section_data, R.string.catalog_data_title),
    States(R.string.catalog_section_states, R.string.catalog_states_title),
    Overlay(R.string.catalog_section_overlay, R.string.catalog_overlay_title),
}

enum class CatalogLanguage(val languageTag: String) {
    English("en"),
    Arabic("ar"),
}
