package com.yourname.financeaccount.ui.auth.adapters

import android.view.View
import android.widget.AdapterView
import android.widget.Spinner

fun Spinner.setOnItemSelectedListener(onItemSelected: (parent: AdapterView<*>, view: View, position: Int, id: Long) -> Unit) {
    this.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
            parent?.let { p ->
                if (view != null) {
                    onItemSelected(p, view, pos, id)
                }
            }
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
}
