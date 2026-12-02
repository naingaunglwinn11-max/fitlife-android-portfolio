package com.fitlife.fitlife

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// -------------------------
// Data class for each slide
// -------------------------
data class OnboardingSlide(val subtitle: String, val tagline: String)

// -------------------------
// Adapter for ViewPager2
// -------------------------
class OnboardingAdapter(private val slides: List<OnboardingSlide>) :
    RecyclerView.Adapter<OnboardingAdapter.SlideViewHolder>() {

    class SlideViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val subtitleText: TextView = view.findViewById(R.id.subtitleText)
        val taglineText: TextView = view.findViewById(R.id.taglineText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlideViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_onboarding_slide, parent, false)
        return SlideViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlideViewHolder, position: Int) {
        val slide = slides[position]
        holder.subtitleText.text = slide.subtitle
        holder.taglineText.text = slide.tagline
    }

    override fun getItemCount(): Int = slides.size
}