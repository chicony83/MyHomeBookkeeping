package com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.chico.myhomebookkeeping.databinding.FragmentEventSettingsBinding

class EventSettingsFragment : Fragment() {
    private var _binding: FragmentEventSettingsBinding? = null
    private val binding get() = _binding!!

    val eventSelectorButton get() = binding.eventSelectorButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
