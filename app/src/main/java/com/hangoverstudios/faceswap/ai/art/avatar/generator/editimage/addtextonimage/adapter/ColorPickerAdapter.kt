package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addtextonimage.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R


class ColorPickerAdapter internal constructor(
    private var context: Context,
    colorPickerColors: List<Int>
) : RecyclerView.Adapter<ColorPickerAdapter.ViewHolder>() {

    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    private var inflater: LayoutInflater
    private val colorPickerColors: List<Int>
    private lateinit var onColorPickerClickListener: OnColorPickerClickListener

    internal constructor(context: Context) : this(context, getDefaultColors(context)) {
        this.context = context
        inflater = LayoutInflater.from(context)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = inflater.inflate(R.layout.color_picker_item_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.colorPickerView.setBackgroundColor(colorPickerColors[position])
    }

    override fun getItemCount(): Int {
        return colorPickerColors.size
    }

    fun setOnColorPickerClickListener(onColorPickerClickListener: OnColorPickerClickListener) {
        this.onColorPickerClickListener = onColorPickerClickListener
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var colorPickerView: View = itemView.findViewById(R.id.color_picker_view)

        init {
            itemView.setOnClickListener {
                onColorPickerClickListener.onColorPickerClickListener(
                    colorPickerColors[adapterPosition]
                )
            }
        }
    }

    interface OnColorPickerClickListener {
        fun onColorPickerClickListener(colorCode: Int)
    }

    companion object {
        fun getDefaultColors(context: Context): List<Int> {
            val colorPickerColors = ArrayList<Int>()
            colorPickerColors.add(ContextCompat.getColor((context), R.color.blue_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.brown_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.green_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.orange_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.red_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.red_orange_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.sky_blue_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.violet_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.white))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.yellow_color_picker))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.yellow_green_color_picker))

// Additional colors
            colorPickerColors.add(ContextCompat.getColor((context), R.color.cyan))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.magenta))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.lavender))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.silver))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.gold))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.light_pink))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.dark_pink))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.light_green))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.dark_green))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.light_blue))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.dark_blue))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.light_yellow))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.dark_yellow))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.light_orange))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.dark_orange))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.light_brown))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.dark_brown))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.teal))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.navy_blue))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.coral))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.turquoise))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.peach))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.plum))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.maroon))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.olive))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.lime_green))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.saffron))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.beige))
            colorPickerColors.add(ContextCompat.getColor((context), R.color.black))



            return colorPickerColors
        }
    }

    init {
        inflater = LayoutInflater.from(context)
        this.colorPickerColors = colorPickerColors
    }
}