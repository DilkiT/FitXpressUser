//package com.example.fitxpress
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.*
//import androidx.recyclerview.widget.RecyclerView
//import com.bumptech.glide.Glide
//
//class TraineeAdapter(private val trainees: List<Trainee>) :
//    RecyclerView.Adapter<TraineeAdapter.TraineeViewHolder>() {
//
//    inner class TraineeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
//        val image: ImageView = view.findViewById(R.id.traineeImage)
//        val name: TextView = view.findViewById(R.id.nameText)
//        val specialty: TextView = view.findViewById(R.id.specialtyText)
//        val experience: TextView = view.findViewById(R.id.experienceText)
//        val fee: TextView = view.findViewById(R.id.feeText)
//        val bookButton: Button = view.findViewById(R.id.bookButton)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TraineeViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_trainee, parent, false)
//        return TraineeViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: TraineeViewHolder, position: Int) {
//        val trainee = trainees[position]
//        holder.name.text = trainee.name
//        holder.specialty.text = trainee.specialty
//        holder.experience.text = "Experience : ${trainee.experience}"
//        holder.fee.text = "Fee: Rs.${trainee.fee} per hour"
//        Glide.with(holder.itemView.context)
//            .load(trainee.imageUrl)
//            .placeholder(R.drawable.ic_person) // optional
//            .into(holder.image)
//
//        holder.bookButton.setOnClickListener {
//            Toast.makeText(holder.itemView.context, "${trainee.name} booked!", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    override fun getItemCount(): Int = trainees.size
//}


package com.example.fitxpress

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class TraineeAdapter(
    private val context: Context,
    private val traineeList: List<Trainee>
) : RecyclerView.Adapter<TraineeAdapter.TraineeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TraineeViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_trainee, parent, false)
        return TraineeViewHolder(view)
    }

    override fun onBindViewHolder(holder: TraineeViewHolder, position: Int) {
        val trainee = traineeList[position]
        holder.name.text = trainee.name
        holder.specialty.text = trainee.specialty
        holder.experience.text = "Experience: ${trainee.experience}"
        holder.fee.text = "Fee: ${trainee.fee} per hour"

        // Load image using Glide
        Glide.with(context)
            .load(trainee.imageUrl)
            .into(holder.image)

        // Book button click -> open BookTraineeActivity
        holder.bookButton.setOnClickListener {
            val intent = Intent(context, BookTraineeActivity::class.java)
            intent.putExtra("name", trainee.name)
            intent.putExtra("specialty", trainee.specialty)
            intent.putExtra("experience", trainee.experience)
            intent.putExtra("fee", trainee.fee)
            intent.putExtra("imageUrl", trainee.imageUrl)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // Needed if context is not Activity
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = traineeList.size

    class TraineeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.imageView)
        val name: TextView = itemView.findViewById(R.id.textName)
        val specialty: TextView = itemView.findViewById(R.id.textSpecialty)
        val experience: TextView = itemView.findViewById(R.id.textExperience)
        val fee: TextView = itemView.findViewById(R.id.textFee)
        val bookButton: Button = itemView.findViewById(R.id.buttonBook)
    }
}