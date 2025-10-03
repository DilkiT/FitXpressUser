//package com.example.fitxpress
//
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.fragment.app.Fragment
//import androidx.fragment.app.viewModels
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//
//class BookTraineeFragment : Fragment() {
//
//    private val viewModel: TraineeViewModel by viewModels()
//    private lateinit var recyclerView: RecyclerView
//    private lateinit var loadingLayout: View
//    private lateinit var noDataText: TextView
//
//    override fun onCreateView(
//        inflater: LayoutInflater, container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        val view = inflater.inflate(R.layout.fragment_book_trainee, container, false)
//
//        recyclerView = view.findViewById(R.id.traineeRecyclerView)
//        recyclerView.layoutManager = LinearLayoutManager(requireContext())
//
//        loadingLayout = view.findViewById(R.id.loadingLayout)
//        noDataText = view.findViewById(R.id.noDataText)
//
//        viewModel.trainees.observe(viewLifecycleOwner) { list ->
//            if (list.isNotEmpty()) {
//                recyclerView.adapter = TraineeAdapter(list)
//                recyclerView.visibility = View.VISIBLE
//                loadingLayout.visibility = View.GONE
//                noDataText.visibility = View.GONE
//            } else {
//                loadingLayout.visibility = View.GONE
//                noDataText.visibility = View.VISIBLE
//            }
//        }
//
//        return view
//    }
//}
