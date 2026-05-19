package com.kelompok.healthtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.healthtrack.data.api.RetrofitClient
import com.kelompok.healthtrack.data.model.*
import com.kelompok.healthtrack.utils.TokenManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DashboardViewModel(private val tokenManager: TokenManager) : ViewModel() {

    private val _activities = MutableStateFlow<List<Activity>>(emptyList())
    val activities = _activities.asStateFlow()

    private val _nutritionList = MutableStateFlow<List<Nutrition>>(emptyList())
    val nutritionList = _nutritionList.asStateFlow()

    private val _sleepList = MutableStateFlow<List<SleepRecord>>(emptyList())
    val sleepList = _sleepList.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    private val _todaySteps = MutableStateFlow(0)
    val todaySteps = _todaySteps.asStateFlow()

    private val _stepSensorStatus = MutableStateFlow("Menyiapkan sensor langkah...")
    val stepSensorStatus = _stepSensorStatus.asStateFlow()

    private var stepCounterBase: Int? = null
    private var stepCounterStartToday = 0

    val totalCaloriesBurned = activities.map { list ->
        list.sumOf { it.calories }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCaloriesIn = nutritionList.map { list ->
        list.sumOf { it.calories }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val averageSleep = sleepList.map { list ->
        if (list.isEmpty()) 0f else list.map { it.duration }.average().toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val weeklyProgress = activities.map { list ->
        // Hitung progres 7 hari terakhir
        val days = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
        val calendar = java.util.Calendar.getInstance()
        val result = mutableListOf<Pair<String, Float>>()
        
        for (i in 6 downTo 0) {
            val tempCal = java.util.Calendar.getInstance()
            tempCal.add(java.util.Calendar.DAY_OF_YEAR, -i)
            val dayName = days[tempCal.get(java.util.Calendar.DAY_OF_WEEK) - 1]
            val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(tempCal.time)
            
            val daySteps = list.filter { it.date == dateStr }.sumOf { it.steps ?: 0 }
            // Jika ini hari ini, tambahkan todaySteps dari sensor
            val totalSteps = if (i == 0) daySteps + _todaySteps.value else daySteps
            
            val progress = (totalSteps / 10000f).coerceAtMost(1f)
            result.add(dayName to progress)
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bmiInfo = userProfile.map { profile ->
        if (profile != null && profile.weight != null && profile.height != null && profile.height > 0) {
            val heightInMeters = profile.height / 100
            val bmi = profile.weight / (heightInMeters * heightInMeters)
            val category = when {
                bmi < 18.5 -> "Kurus"
                bmi < 25.0 -> "Ideal"
                bmi < 30.0 -> "Gemuk"
                else -> "Obesitas"
            }
            "BMI: %.1f (%s)".format(bmi, category)
        } else {
            "Data BMI tidak tersedia"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Menghitung...")

    init {
        // PERBAIKAN: Restore registered user dari persistent storage saat init
        viewModelScope.launch {
            tokenManager.registeredUserFlow.collect { savedRegisteredUser ->
                if (savedRegisteredUser != null) {
                    AuthViewModel.registeredUser = savedRegisteredUser
                    // Jika sedang login (bukan demo), reload data untuk memastikan profil terupdate
                    if (_userProfile.value?.name == "Demo User") {
                        loadAllData()
                    }
                }
            }
        }

        // Langkah kaki sekarang dihitung dari sensor langkah Android,
        // bukan simulasi random, supaya HP yang hanya bergerak tidak otomatis menambah langkah.
    }

    fun loadAllData() {
        viewModelScope.launch {
            // STEP 1: Pastikan registered user di-restore dari persistent storage
            val savedRegisteredUser = tokenManager.registeredUserFlow.first()
            if (savedRegisteredUser != null) {
                AuthViewModel.registeredUser = savedRegisteredUser
            }

            // STEP 2: Jika ada registered user (akun pribadi), tampilkan langsung
            if (AuthViewModel.registeredUser != null) {
                val reg = AuthViewModel.registeredUser!!
                _userProfile.value = UserProfile(
                    name = reg.name,
                    email = reg.email,
                    age = reg.age,
                    weight = reg.weight,
                    height = reg.height,
                    goal = reg.goal
                )
                // Jika data masih kosong (baru login), buat data awal jika perlu
                // Di sini kita bisa biarkan kosong atau tambahkan placeholder data
                return@launch
            }

            // STEP 3: Jika tidak ada registered user, cek token untuk akun server/demo
            val token = tokenManager.tokenFlow.first()
            if (token == null) {
                // Tidak ada token dan tidak ada registered user -> Tampilkan Demo User
                _userProfile.value = UserProfile(name = "Demo User", email = "demo@healthtrack.com", goal = "Jaga BB")
                if (_activities.value.isEmpty()) {
                    _activities.value = listOf(
                        Activity(type = "Lari Pagi", duration = 30, calories = 250, steps = 3000, date = getCurrentDate()),
                        Activity(type = "Bersepeda", duration = 45, calories = 400, steps = 0, date = getCurrentDate())
                    )
                }
                if (_nutritionList.value.isEmpty()) {
                    _nutritionList.value = listOf(
                        Nutrition(
                            foodName = "Mi Goreng Jumbo", 
                            calories = 550, 
                            mealType = "Lunch", 
                            date = getCurrentDate(),
                            imageUrl = "https://www.indomie.com/uploads/product/category_indomie-mi-goreng_094708304.png"
                        ),
                        Nutrition(foodName = "Ayam Bakar", calories = 300, mealType = "Lunch", date = getCurrentDate())
                    )
                }
                if (_sleepList.value.isEmpty()) {
                    _sleepList.value = listOf(
                        SleepRecord(bedtime = "22:00", wakeTime = "06:00", duration = 8f, quality = 5, date = getCurrentDate()),
                        SleepRecord(bedtime = "23:00", wakeTime = "06:30", duration = 7.5f, quality = 4, date = getCurrentDate())
                    )
                }
                if (_todaySteps.value == 0) _todaySteps.value = 0
            } else {
                // Ada token -> Load dari server
                loadFromServer(token)
            }
        }
    }

    private fun getCurrentDate(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }

    private suspend fun loadFromServer(token: String) {
        val bearerToken = "Bearer $token"
        try {
            coroutineScope {
                val profileDeferred = async { RetrofitClient.instance.getProfile(bearerToken) }
                val activitiesDeferred = async { RetrofitClient.instance.getActivities(bearerToken) }
                val nutritionDeferred = async { RetrofitClient.instance.getNutrition(bearerToken) }
                val sleepDeferred = async { RetrofitClient.instance.getSleep(bearerToken) }

                _userProfile.value = profileDeferred.await()
                _activities.value = activitiesDeferred.await()
                _nutritionList.value = nutritionDeferred.await()
                _sleepList.value = sleepDeferred.await()
            }
            
            val stepsFromServer = _activities.value.sumOf { it.steps ?: 0 }
            _todaySteps.value = stepsFromServer
        } catch (e: Exception) {
            if (AuthViewModel.registeredUser == null) {
                _userProfile.value = UserProfile(name = "Demo User", email = "demo@healthtrack.com", goal = "Jaga BB")
                _activities.value = listOf(
                    Activity(type = "Lari Pagi", duration = 30, calories = 250, steps = 3000, date = "2024-05-20"),
                    Activity(type = "Bersepeda", duration = 45, calories = 400, steps = 0, date = "2024-05-21")
                )
                _todaySteps.value = 0
            }
        }
    }

    fun recordDetectedStep() {
        if (_userProfile.value?.name != null) {
            _todaySteps.value += 1
        }
    }

    fun updateStepsFromCounter(totalStepsSinceBoot: Int) {
        if (_userProfile.value?.name == null) return

        if (stepCounterBase == null) {
            stepCounterBase = totalStepsSinceBoot
            stepCounterStartToday = _todaySteps.value
            return
        }

        val base = stepCounterBase ?: totalStepsSinceBoot
        val newSteps = (totalStepsSinceBoot - base).coerceAtLeast(0)
        _todaySteps.value = stepCounterStartToday + newSteps
    }

    fun setStepSensorStatus(status: String) {
        _stepSensorStatus.value = status
    }

    fun addActivity(activity: Activity) {
        val currentList = _activities.value.toMutableList()
        currentList.add(0, activity)
        _activities.value = currentList
        
        if (activity.steps != null && activity.steps > 0) {
            _todaySteps.value += activity.steps
        }
    }

    fun removeActivity(activity: Activity) {
        val currentList = _activities.value.toMutableList()
        currentList.remove(activity)
        _activities.value = currentList
        
        if (activity.steps != null && activity.steps > 0) {
            _todaySteps.value = (_todaySteps.value - activity.steps).coerceAtLeast(0)
        }
    }

    fun addNutrition(nutrition: Nutrition) {
        val currentList = _nutritionList.value.toMutableList()
        currentList.add(0, nutrition)
        _nutritionList.value = currentList
    }

    fun removeNutrition(nutrition: Nutrition) {
        val currentList = _nutritionList.value.toMutableList()
        currentList.remove(nutrition)
        _nutritionList.value = currentList
    }

    fun addSleepRecord(record: SleepRecord) {
        val currentList = _sleepList.value.toMutableList()
        currentList.add(0, record)
        _sleepList.value = currentList
    }

    fun removeSleepRecord(record: SleepRecord) {
        val currentList = _sleepList.value.toMutableList()
        currentList.remove(record)
        _sleepList.value = currentList
    }
}
