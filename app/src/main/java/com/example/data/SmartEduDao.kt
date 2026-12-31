package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartEduDao {
    // Users & Auth
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE identifier = :identifier AND role = :role LIMIT 1")
    suspend fun getUserByIdentifierAndRole(identifier: String, role: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    suspend fun countUsersByRole(role: String): Int

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    // Student Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentRecords(students: List<StudentRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentRecord(student: StudentRecordEntity)

    @Query("SELECT * FROM student_records ORDER BY className ASC, rollNo ASC")
    fun observeAllStudents(): Flow<List<StudentRecordEntity>>

    @Query("SELECT * FROM student_records WHERE studentId = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: String): StudentRecordEntity?

    @Query("SELECT * FROM student_records WHERE studentId = :studentId LIMIT 1")
    fun observeStudentById(studentId: String): Flow<StudentRecordEntity?>

    @Query("DELETE FROM student_records WHERE studentId = :studentId")
    suspend fun deleteStudentRecord(studentId: String)

    @Query("SELECT COUNT(*) FROM student_records")
    suspend fun countStudents(): Int

    // Teacher Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherRecords(teachers: List<TeacherRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacherRecord(teacher: TeacherRecordEntity)

    @Query("SELECT * FROM teacher_records ORDER BY fullName ASC")
    fun observeAllTeachers(): Flow<List<TeacherRecordEntity>>

    @Query("DELETE FROM teacher_records WHERE teacherId = :teacherId")
    suspend fun deleteTeacherRecord(teacherId: String)

    @Query("SELECT COUNT(*) FROM teacher_records")
    suspend fun countTeachers(): Int

    // School Classes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchoolClasses(classes: List<SchoolClassEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchoolClass(schoolClass: SchoolClassEntity)

    @Query("SELECT * FROM school_classes ORDER BY className ASC")
    fun observeSchoolClasses(): Flow<List<SchoolClassEntity>>

    @Query("DELETE FROM school_classes WHERE className = :className")
    suspend fun deleteSchoolClass(className: String)

    @Query("SELECT COUNT(*) FROM school_classes")
    suspend fun countSchoolClasses(): Int

    // School Settings
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchoolSettings(settings: SchoolSettingsEntity)

    @Query("SELECT * FROM school_settings WHERE id = 1 LIMIT 1")
    fun observeSchoolSettings(): Flow<SchoolSettingsEntity?>

    @Query("SELECT * FROM school_settings WHERE id = 1 LIMIT 1")
    suspend fun getSchoolSettings(): SchoolSettingsEntity?

    // Attendance
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(records: List<AttendanceEntity>)

    @Query("SELECT * FROM attendance ORDER BY date DESC, updatedAt DESC")
    fun observeAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun observeAttendanceForStudent(studentId: String): Flow<List<AttendanceEntity>>

    @Query("SELECT COUNT(*) FROM attendance")
    suspend fun countAttendance(): Int

    // Homework
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: HomeworkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeworkList(items: List<HomeworkEntity>)

    @Query("SELECT * FROM homework ORDER BY createdAt DESC")
    fun observeAllHomework(): Flow<List<HomeworkEntity>>

    @Query("DELETE FROM homework WHERE id = :id")
    suspend fun deleteHomework(id: Long)

    @Query("SELECT COUNT(*) FROM homework")
    suspend fun countHomework(): Int

    // Homework Completions
    @Query("SELECT homeworkId FROM homework_completions WHERE studentId = :studentId")
    fun observeCompletedHomeworkIds(studentId: String): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markHomeworkCompleted(entity: HomeworkCompletionEntity)

    @Query("DELETE FROM homework_completions WHERE studentId = :studentId AND homeworkId = :homeworkId")
    suspend fun unmarkHomeworkCompleted(studentId: String, homeworkId: Long)

    // Marks / Results
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMarks(marks: List<MarkEntity>)

    @Query("SELECT * FROM marks ORDER BY examTitle ASC, subject ASC")
    fun observeAllMarks(): Flow<List<MarkEntity>>

    @Query("SELECT * FROM marks WHERE studentId = :studentId ORDER BY examTitle ASC, subject ASC")
    fun observeMarksForStudent(studentId: String): Flow<List<MarkEntity>>

    @Query("SELECT COUNT(*) FROM marks")
    suspend fun countMarks(): Int

    // Timetable
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableList(items: List<TimetableEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(item: TimetableEntity): Long

    @Query("SELECT * FROM timetable ORDER BY startTime ASC")
    fun observeAllTimetable(): Flow<List<TimetableEntity>>

    @Query("DELETE FROM timetable WHERE id = :id")
    suspend fun deleteTimetable(id: Long)

    @Query("SELECT COUNT(*) FROM timetable")
    suspend fun countTimetable(): Int

    // Announcements
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(items: List<AnnouncementEntity>)

    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: Long)

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun countAnnouncements(): Int

    // Online Classes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOnlineClass(item: OnlineClassEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOnlineClasses(items: List<OnlineClassEntity>)

    @Query("SELECT * FROM online_classes ORDER BY createdAt DESC")
    fun observeOnlineClasses(): Flow<List<OnlineClassEntity>>

    @Query("UPDATE online_classes SET status = :status WHERE id = :id")
    suspend fun updateOnlineClassStatus(id: Long, status: String)

    @Query("DELETE FROM online_classes WHERE id = :id")
    suspend fun deleteOnlineClass(id: Long)

    @Query("SELECT COUNT(*) FROM online_classes")
    suspend fun countOnlineClasses(): Int

    // Fees & Payment Proofs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeVouchers(items: List<FeeVoucherEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeVoucher(item: FeeVoucherEntity): Long

    @Query("SELECT * FROM fee_vouchers ORDER BY id DESC")
    fun observeAllFeeVouchers(): Flow<List<FeeVoucherEntity>>

    @Query("SELECT * FROM fee_vouchers WHERE studentId = :studentId ORDER BY id DESC")
    fun observeFeeVouchersForStudent(studentId: String): Flow<List<FeeVoucherEntity>>

    @Query("UPDATE fee_vouchers SET status = :status WHERE id = :voucherId")
    suspend fun updateFeeVoucherStatus(voucherId: Long, status: String)

    @Query("SELECT COUNT(*) FROM fee_vouchers")
    suspend fun countFeeVouchers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentProof(proof: PaymentProofEntity): Long

    @Query("SELECT * FROM payment_proofs ORDER BY submittedAt DESC")
    fun observeAllPaymentProofs(): Flow<List<PaymentProofEntity>>

    @Query("SELECT * FROM payment_proofs WHERE studentId = :studentId ORDER BY submittedAt DESC")
    fun observePaymentProofsForStudent(studentId: String): Flow<List<PaymentProofEntity>>

    @Query("UPDATE payment_proofs SET status = :status, reviewReason = :reason, reviewedAt = :reviewedAt WHERE id = :proofId")
    suspend fun updatePaymentProofReview(proofId: Long, status: String, reason: String, reviewedAt: Long)

    // Notifications
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<NotificationEntity>)

    @Query("SELECT * FROM notifications WHERE recipientRole = 'ALL' OR recipientRole = :role ORDER BY createdAt DESC")
    fun observeNotificationsForRole(role: String): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientRole = 'ALL' OR recipientRole = :role")
    suspend fun markAllNotificationsRead(role: String)

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun countNotifications(): Int

    // Transport Live
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransportBus(bus: TransportBusEntity)

    @Query("SELECT * FROM transport_buses ORDER BY routeId ASC")
    fun observeTransportBuses(): Flow<List<TransportBusEntity>>

    @Query("SELECT COUNT(*) FROM transport_buses")
    suspend fun countTransportBuses(): Int
}
