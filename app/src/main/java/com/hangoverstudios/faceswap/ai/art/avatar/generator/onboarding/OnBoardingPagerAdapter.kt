package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding

import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.MyAppOpen
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R
import com.hangoverstudios.faceswap.ai.art.avatar.generator.databinding.OnboardingPageItemBinding
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity.OnBoardingPage
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity.OnBoardingPageModel
import java.lang.reflect.Type

class OnBoardingPagerAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val onBoardingPageList = getOnBoardingPagesFromRemote()
    private val onBoardingPageListLocal = OnBoardingPage.entries.toTypedArray()

    private val viewHolderMap = SparseArray<PagerViewHolder>()
    private var recyclerView: RecyclerView? = null

    companion object {
        const val TYPE_REGULAR = 0
        const val TYPE_FULL_AD = 1
    }

    fun getOnBoardingPagesFromRemote(): List<OnBoardingPageModel> {
        if (RemoteValues.getRemoteValues()?.isImageFromLoacl == true) {
            val context = MyAppOpen.getContext()
            return OnBoardingPage.entries.map {
                OnBoardingPageModel(
                    title = context.getString(it.titleResource),
                    subTitle = context.getString(it.subTitleResource),
                    description = context.getString(it.descriptionResource),
                    imageUrl = it.logoResource.toString(), // drawable ID as string
                    isEnabled = true,
                    isAd = false
                )
            }
        }

        val json = RemoteValues.getRemoteValues()?.onboarding_pages_config ?: return emptyList()

        return try {
            val gson = Gson()
            val typeToken = object : TypeToken<List<OnBoardingPageModel>>() {}.type
            val pages = gson.fromJson<List<OnBoardingPageModel>>(json, typeToken)
                .filter { it.isEnabled }
                .toMutableList()

            // Inject ad after second page
            if (RemoteValues.getRemoteValues().isEnableFullNative && pages.size >= 2) {
                pages.add(
                    2,
                    OnBoardingPageModel(
                        title = "", subTitle = "", description = "", imageUrl = "", isEnabled = true, isAd = true
                    )
                )
            }

            pages
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (onBoardingPageList[position].isAd) TYPE_FULL_AD else TYPE_REGULAR
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        this.recyclerView = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_FULL_AD -> {
                val view = inflater.inflate(R.layout.layout_native_full_container, parent, false)
                FullAdViewHolder(view)
            }
            else -> {
                val binding = OnboardingPageItemBinding.inflate(inflater, parent, false)
                PagerViewHolder(binding)
            }
        }
    }



    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val page = onBoardingPageList[position]
//        holder.bind(onBoardingPageList[position])

        when (holder) {
            is PagerViewHolder -> {
                holder.bind(page)
                val context = holder.binding.nativeAD.context
                val commonMethods = CommonMethods.getInstance()

                if (commonMethods != null && !commonMethods.isPremiumUser) {
                    holder.binding.nativeAD.postDelayed({
                        if (RemoteValues.getRemoteValues()?.isEnableFullNative == true) {
                            when (position) {
                                0 -> CachedNativeAd.showNativeAdOB1(
                                    context,
                                    holder.binding.nativeAD,
                                    "ca-app-pub-9569880823887785/6297558843"
                                )

                                1 -> CachedNativeAd.showNativeAdOB2(
                                    context,
                                    holder.binding.nativeAD,
                                    "ca-app-pub-9569880823887785/8632078141"
                                )

                                3 -> CachedNativeAd.showNativeAdOB3(
                                    context,
                                    holder.binding.nativeAD,
                                    "ca-app-pub-9569880823887785/7318996472"
                                )

                                else -> holder.binding.nativeAD.visibility = View.INVISIBLE
                            }
                        }else{
                            when (position) {
                                0 -> CachedNativeAd.showNativeAdOB1(
                                    context,
                                    holder.binding.nativeAD,
                                    "ca-app-pub-9569880823887785/6297558843"
                                )

                                1 -> CachedNativeAd.showNativeAdOB2(
                                    context,
                                    holder.binding.nativeAD,
                                    "ca-app-pub-9569880823887785/8632078141"
                                )

                                2 -> CachedNativeAd.showNativeAdOB3(
                                    context,
                                    holder.binding.nativeAD,
                                    "ca-app-pub-9569880823887785/7318996472"
                                )

                                else -> holder.binding.nativeAD.visibility = View.INVISIBLE
                            }
                        }


                    }, 500)
                } else {
                    holder.binding.nativeAD.visibility = View.INVISIBLE
                }

                viewHolderMap.put(position, holder)
            }

            is FullAdViewHolder -> {
                holder.adViewContainer.postDelayed({
                    CachedNativeAd.showNativeAdFull(
                        holder.itemView.context,
                        holder.adViewContainer,
                        "ca-app-pub-9569880823887785/1788592293"
                    )
                }, 500)
            }
        }


    }

    override fun getItemCount(): Int = onBoardingPageList.size

    fun getViewHolder(position: Int): PagerViewHolder? {
        return viewHolderMap[position]
            ?: recyclerView?.findViewHolderForAdapterPosition(position) as? PagerViewHolder
    }

    class PagerViewHolder(val binding: OnboardingPageItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(model: OnBoardingPageModel) {
            if (model.isAd) {
                binding.titleTv.visibility = View.GONE
                binding.subTitleTv.visibility = View.GONE
                binding.descTV.visibility = View.GONE
                binding.img.visibility = View.GONE
                return
            }

            if(model.title=="Baby Generator"){
                if (RemoteValues.getRemoteValues().isEnableHand) {
                    binding.swipeHint.visibility = View.VISIBLE
                }else{
                    binding.swipeHint.visibility = View.GONE
                }
            }else{
                binding.swipeHint.visibility = View.GONE
            }

            binding.titleTv.text = model.title
            binding.subTitleTv.text = model.subTitle
            binding.descTV.text = model.description

            if (RemoteValues.getRemoteValues()?.isImageFromLoacl == true) {
                try {
                    val drawableResId = model.imageUrl.toInt()
                    Glide.with(binding.root.context)
                        .load(drawableResId)
                        .dontAnimate()
                        .into(binding.img)
                } catch (e: NumberFormatException) {
                    binding.img.visibility = View.GONE
                }
            } else {
                Glide.with(binding.root.context)
                    .load(model.imageUrl)
                    .dontAnimate()
                    .into(binding.img)
            }
        }
    }

    class FullAdViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val adViewContainer: FrameLayout = itemView.findViewById(R.id.nativeAD)
    }
}

