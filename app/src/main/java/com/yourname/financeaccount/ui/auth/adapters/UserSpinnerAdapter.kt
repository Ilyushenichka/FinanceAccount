package com.yourname.financeaccount.ui.auth.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import coil.load
import com.yourname.financeaccount.R
import com.yourname.financeaccount.data.db.entities.UserEntity

class UserSpinnerAdapter(
    context: Context,
    private val users: List<UserEntity>
) : ArrayAdapter<UserEntity>(context, 0, users) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Отображается, когда элемент выбран
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.spinner_item_user, parent, false)
        bindView(view, users[position])
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Отображается в выпадающем списке
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.spinner_dropdown_user, parent, false)
        bindView(view, users[position])
        return view
    }

    private fun bindView(view: View, user: UserEntity) {
        val ivPhoto = view.findViewById<ImageView>(R.id.imageProfile)
        val tvName = view.findViewById<TextView>(R.id.textName)

        tvName.text = user.fullName

        if (!user.profilePhoto.isNullOrEmpty()) {
            ivPhoto.load(user.profilePhoto) {
                placeholder(R.drawable.ic_launcher_foreground)
                error(R.drawable.ic_launcher_foreground)
            }
        } else {
            ivPhoto.setImageResource(R.drawable.ic_launcher_foreground)
        }
    }
}
