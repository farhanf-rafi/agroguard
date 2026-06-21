package com.example.agroguardai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.agroguardai.R
import com.example.agroguardai.databinding.FragmentOnboardingBinding

class OnboardingFragment : Fragment() {
    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!
    private var currentPage = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = OnboardingPagerAdapter(this)
        binding.viewpager.adapter = adapter

        binding.skipButton.setOnClickListener {
            findNavController().navigate(R.id.action_onboarding_to_home)
        }

        binding.nextButton.setOnClickListener {
            if (currentPage < 2) {
                binding.viewpager.currentItem = currentPage + 1
            } else {
                findNavController().navigate(R.id.action_onboarding_to_home)
            }
        }

        binding.viewpager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentPage = position
                updateIndicators()
                binding.nextButton.text = if (position == 2) getString(R.string.onboarding_get_started) else getString(R.string.onboarding_next)
            }
        })

        updateIndicators()
    }

    private fun updateIndicators() {
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3)
        dots.forEachIndexed { index, dot ->
            if (index == currentPage) {
                dot.setBackgroundColor(resources.getColor(R.color.md_theme_light_primary, null))
            } else {
                dot.setBackgroundColor(resources.getColor(R.color.white, null))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class OnboardingPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    private val pages = listOf(
        OnboardingPageData("Detect Diseases", "Scan or upload leaf images to detect plant diseases in seconds using AI", "🔍"),
        OnboardingPageData("Expert Insights", "Get detailed information about symptoms, causes, and treatment options", "📚"),
        OnboardingPageData("Track Your Garden", "Save your scans and build a history of your plant health", "📊")
    )

    override fun getItemCount(): Int = pages.size

    override fun createFragment(position: Int): Fragment {
        return OnboardingPageFragment.newInstance(pages[position])
    }
}

data class OnboardingPageData(val title: String, val description: String, val emoji: String)

class OnboardingPageFragment : Fragment() {
    private val pageData: OnboardingPageData? by lazy {
        arguments?.let {
            OnboardingPageData(
                it.getString("title") ?: "",
                it.getString("description") ?: "",
                it.getString("emoji") ?: ""
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.item_onboarding_page, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pageData?.let {
            view.findViewById<android.widget.ImageView>(R.id.onboarding_image).scaleType = android.widget.ImageView.ScaleType.CENTER
            view.findViewById<android.widget.TextView>(R.id.onboarding_title).text = it.title
            view.findViewById<android.widget.TextView>(R.id.onboarding_description).text = it.description
        }
    }

    companion object {
        fun newInstance(pageData: OnboardingPageData) = OnboardingPageFragment().apply {
            arguments = Bundle().apply {
                putString("title", pageData.title)
                putString("description", pageData.description)
                putString("emoji", pageData.emoji)
            }
        }
    }
}

