package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

class SmartEduRepository(
    private val dao: SmartEduDao,
    private val sessionPrefs: SessionPreferences
) {
    // Reactive streams
    val allStudents: Flow<List<StudentRecordEntity>> = dao.observeAllStudents()
    val allTeachers: Flow<List<TeacherRecordEntity>> = dao.observeAllTeachers()
    val allClasses: Flow<List<SchoolClassEntity>> = dao.observeSchoolClasses()
    val schoolSettings: Flow<SchoolSettingsEntity?> = dao.observeSchoolSettings()
    val allAttendance: Flow<List<AttendanceEntity>> = dao.observeAllAttendance()
    val allHomework: Flow<List<HomeworkEntity>> = dao.observeAllHomework()
    val allMarks: Flow<List<MarkEntity>> = dao.observeAllMarks()
    val allTimetable: Flow<List<TimetableEntity>> = dao.observeAllTimetable()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = dao.observeAnnouncements()
    val allOnlineClasses: Flow<List<OnlineClassEntity>> = dao.observeOnlineClasses()
    val allTransportBuses: Flow<List<TransportBusEntity>> = dao.observeTransportBuses()
    val allFeeVouchers: Flow<List<FeeVoucherEntity>> = dao.observeAllFeeVouchers()
    val allPaymentProofs: Flow<List<PaymentProofEntity>> = dao.observeAllPaymentProofs()

    fun observeStudentById(studentId: String): Flow<StudentRecordEntity?> =
        dao.observeStudentById(studentId)

    fun observeAttendanceForStudent(studentId: String): Flow<List<AttendanceEntity>> =
        dao.observeAttendanceForStudent(studentId)

    fun observeCompletedHomeworkIds(studentId: String): Flow<List<Long>> =
        dao.observeCompletedHomeworkIds(studentId)

    fun observeMarksForStudent(studentId: String): Flow<List<MarkEntity>> =
        dao.observeMarksForStudent(studentId)

    fun observeFeeVouchersForStudent(studentId: String): Flow<List<FeeVoucherEntity>> =
        dao.observeFeeVouchersForStudent(studentId)

    fun observePaymentProofsForStudent(studentId: String): Flow<List<PaymentProofEntity>> =
        dao.observePaymentProofsForStudent(studentId)

    fun observeNotificationsForRole(role: UserRole): Flow<List<NotificationEntity>> =
        dao.observeNotificationsForRole(role.dbValue)

    // Session restore
    suspend fun restoreSession(): UserProfile? = withContext(Dispatchers.IO) {
        ensureSeeded()
        val savedId = sessionPrefs.getSavedUserId()
        val savedRole = sessionPrefs.getSavedUserRole()
        if (savedId <= 0L || savedRole == null) return@withContext null
        val user = dao.getUserById(savedId) ?: run {
            sessionPrefs.clearSession()
            return@withContext null
        }
        if (user.role != savedRole.dbValue) {
            sessionPrefs.clearSession()
            return@withContext null
        }
        user.toProfile()
    }

    fun logout() {
        sessionPrefs.clearSession()
    }

    // Auth
    suspend fun login(role: UserRole, rawIdentifier: String, password: String): AuthResult {
        val identifier = normalizeIdentifier(role, rawIdentifier)
        if (identifier.isBlank()) {
            val label = if (role == UserRole.STUDENT) "Student ID" else "email address"
            return AuthResult.Error("Please enter your $label.")
        }
        if (password.isBlank()) {
            return AuthResult.Error("Please enter your password.")
        }
        val user = withContext(Dispatchers.IO) {
            dao.getUserByIdentifierAndRole(identifier, role.dbValue)
        } ?: return AuthResult.Error(
            if (role == UserRole.STUDENT) {
                "No ${role.displayName} account found for ID '$identifier'."
            } else {
                "No ${role.displayName} account found for '$identifier'."
            }
        )

        val valid = withContext(Dispatchers.Default) {
            PasswordHasher.verifyPassword(password, user.passwordSalt, user.passwordHash)
        }
        if (!valid) {
            return AuthResult.Error("Incorrect password. Please check your password and try again.")
        }
        sessionPrefs.saveSession(user.id, role)
        return AuthResult.Success(user.toProfile())
    }

    suspend fun signUp(
        role: UserRole,
        fullName: String,
        rawIdentifier: String,
        detail: String,
        phone: String,
        linkedStudentId: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        val cleanName = fullName.trim()
        val identifier = normalizeIdentifier(role, rawIdentifier)
        if (cleanName.length < 2) {
            return AuthResult.Error("Please enter your full name.")
        }
        if (role == UserRole.STUDENT) {
            if (identifier.length < 3) {
                return AuthResult.Error("Please enter a valid Student ID (e.g. SE-2026-010).")
            }
        } else {
            if (!identifier.contains("@") || !identifier.contains(".")) {
                return AuthResult.Error("Please enter a valid email address.")
            }
        }
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters.")
        }
        if (password != confirmPassword) {
            return AuthResult.Error("Passwords do not match.")
        }

        val existing = withContext(Dispatchers.IO) {
            dao.getUserByIdentifierAndRole(identifier, role.dbValue)
        }
        if (existing != null) {
            return AuthResult.Error("An account with this identifier already exists for ${role.displayName}.")
        }

        val (salt, hash) = withContext(Dispatchers.Default) {
            val s = PasswordHasher.generateSalt()
            val h = PasswordHasher.hashPassword(password, s)
            s to h
        }

        val normalizedChildId = when (role) {
            UserRole.PARENT -> linkedStudentId.trim().uppercase(Locale.US)
                .ifBlank { AcademicDefaults.DEMO_STUDENT_ID }
            UserRole.STUDENT -> identifier
            else -> ""
        }

        val assignedDetail = detail.trim().ifBlank {
            when (role) {
                UserRole.TEACHER -> "Mathematics"
                UserRole.STUDENT -> AcademicDefaults.classes.first()
                UserRole.PARENT -> "Guardian"
            }
        }

        return withContext(Dispatchers.IO) {
            val entity = UserEntity(
                role = role.dbValue,
                identifier = identifier,
                fullName = cleanName,
                detail = assignedDetail,
                phone = phone.trim(),
                linkedStudentId = normalizedChildId,
                passwordSalt = salt,
                passwordHash = hash,
                isDemo = false
            )
            val newId = dao.insertUser(entity)
            if (role == UserRole.STUDENT) {
                val existingStudent = dao.getStudentById(identifier)
                if (existingStudent == null) {
                    dao.insertStudentRecord(
                        StudentRecordEntity(
                            studentId = identifier,
                            fullName = cleanName,
                            className = assignedDetail,
                            rollNo = "NEW",
                            parentEmail = "",
                            isDemo = false
                        )
                    )
                    dao.insertFeeVouchers(
                        listOf(
                            FeeVoucherEntity(
                                voucherNo = "FV-${identifier.takeLast(4)}-01",
                                studentId = identifier,
                                title = "Monthly Tuition Fee",
                                month = "January 2027",
                                amount = 8500.0,
                                dueDate = "10 Jan 2027",
                                status = "UNPAID",
                                isDemo = true
                            )
                        )
                    )
                }
            } else if (role == UserRole.TEACHER) {
                dao.upsertTeacherRecord(
                    TeacherRecordEntity(
                        teacherId = "TCH-${newId.toString().padStart(3, '0')}",
                        fullName = cleanName,
                        email = identifier,
                        subject = assignedDetail,
                        assignedClass = AcademicDefaults.classes.first(),
                        phone = phone.trim(),
                        isDemo = false
                    )
                )
            }
            sessionPrefs.saveSession(newId, role)
            AuthResult.Success(entity.copy(id = newId).toProfile())
        }
    }

    private fun normalizeIdentifier(role: UserRole, raw: String): String =
        if (role == UserRole.STUDENT) raw.trim().uppercase(Locale.US)
        else raw.trim().lowercase(Locale.US)

    // Settings
    suspend fun updateSchoolName(name: String) = withContext(Dispatchers.IO) {
        val current = dao.getSchoolSettings() ?: SchoolSettingsEntity()
        dao.upsertSchoolSettings(current.copy(id = 1, schoolName = name.trim().ifBlank { "SMART EDU" }))
    }

    suspend fun updateSchoolLogo(path: String) = withContext(Dispatchers.IO) {
        val current = dao.getSchoolSettings() ?: SchoolSettingsEntity()
        dao.upsertSchoolSettings(current.copy(id = 1, logoPath = path))
    }

    suspend fun updateThemePreset(preset: ThemePreset) = withContext(Dispatchers.IO) {
        val current = dao.getSchoolSettings() ?: SchoolSettingsEntity()
        dao.upsertSchoolSettings(current.copy(id = 1, themePreset = preset.dbValue))
    }

    // School Records — Students, Teachers, Classes, Fees
    suspend fun saveStudentRecord(student: StudentRecordEntity) = withContext(Dispatchers.IO) {
        val clean = student.copy(
            studentId = student.studentId.trim().uppercase(Locale.US),
            fullName = student.fullName.trim(),
            className = student.className.trim(),
            rollNo = student.rollNo.trim(),
            parentEmail = student.parentEmail.trim().lowercase(Locale.US)
        )
        dao.insertStudentRecord(clean)
        dao.insertNotification(
            NotificationEntity(
                recipientRole = "TEACHER",
                title = "Class Roster Updated",
                body = "${clean.fullName} (${clean.studentId}) is enrolled in ${clean.className}.",
                category = "GENERAL",
                isRead = false,
                isDemo = false
            )
        )
    }

    suspend fun deleteStudentRecord(studentId: String) = withContext(Dispatchers.IO) {
        dao.deleteStudentRecord(studentId)
    }

    suspend fun saveTeacherRecord(teacher: TeacherRecordEntity) = withContext(Dispatchers.IO) {
        dao.upsertTeacherRecord(
            teacher.copy(
                teacherId = teacher.teacherId.trim().uppercase(Locale.US),
                fullName = teacher.fullName.trim(),
                email = teacher.email.trim().lowercase(Locale.US),
                subject = teacher.subject.trim(),
                assignedClass = teacher.assignedClass.trim(),
                phone = teacher.phone.trim()
            )
        )
    }

    suspend fun deleteTeacherRecord(teacherId: String) = withContext(Dispatchers.IO) {
        dao.deleteTeacherRecord(teacherId)
    }

    suspend fun saveSchoolClass(schoolClass: SchoolClassEntity) = withContext(Dispatchers.IO) {
        dao.upsertSchoolClass(
            schoolClass.copy(
                className = schoolClass.className.trim(),
                section = schoolClass.section.trim(),
                homeroomTeacher = schoolClass.homeroomTeacher.trim(),
                room = schoolClass.room.trim()
            )
        )
    }

    suspend fun deleteSchoolClass(className: String) = withContext(Dispatchers.IO) {
        dao.deleteSchoolClass(className)
    }

    suspend fun createFeeVoucher(
        studentId: String,
        title: String,
        month: String,
        amount: Double,
        dueDate: String
    ) = withContext(Dispatchers.IO) {
        val voucherNo = "FV-${System.currentTimeMillis().toString().takeLast(6)}"
        dao.insertFeeVoucher(
            FeeVoucherEntity(
                voucherNo = voucherNo,
                studentId = studentId.trim().uppercase(Locale.US),
                title = title.trim(),
                month = month.trim(),
                amount = amount,
                dueDate = dueDate.trim(),
                status = "UNPAID",
                isDemo = false
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = "PARENT",
                title = "Fee Due: ${formatCurrency(amount)}",
                body = "New voucher $voucherNo ($title - $month) for $studentId is due on $dueDate.",
                category = "FEES",
                isRead = false,
                isDemo = false
            )
        )
    }

    suspend fun approvePaymentProof(proof: PaymentProofEntity, reason: String) =
        withContext(Dispatchers.IO) {
            val note = reason.trim().ifBlank { "Verified by School Accounts" }
            dao.updatePaymentProofReview(proof.id, "APPROVED", note, System.currentTimeMillis())
            dao.updateFeeVoucherStatus(proof.voucherId, "PAID")
            dao.insertNotification(
                NotificationEntity(
                    recipientRole = "PARENT",
                    title = "Fee Payment Approved",
                    body = "Voucher ${proof.voucherNo} (TXN: ${proof.transactionId}) has been approved. Note: $note",
                    category = "FEES",
                    isRead = false,
                    isDemo = false
                )
            )
        }

    suspend fun rejectPaymentProof(proof: PaymentProofEntity, reason: String) =
        withContext(Dispatchers.IO) {
            val cleanReason = reason.trim().ifBlank { "Receipt could not be verified. Please re-upload." }
            dao.updatePaymentProofReview(proof.id, "REJECTED", cleanReason, System.currentTimeMillis())
            dao.updateFeeVoucherStatus(proof.voucherId, "REJECTED")
            dao.insertNotification(
                NotificationEntity(
                    recipientRole = "PARENT",
                    title = "Fee Payment Rejected",
                    body = "Voucher ${proof.voucherNo} was rejected. Reason: $cleanReason",
                    category = "FEES",
                    isRead = false,
                    isDemo = false
                )
            )
        }

    // Teacher Actions (Connected to Parent & Student)
    suspend fun saveAttendance(
        className: String,
        date: String,
        statuses: Map<String, String>,
        teacherName: String
    ) = withContext(Dispatchers.IO) {
        val records = statuses.map { (studentId, status) ->
            AttendanceEntity(
                studentId = studentId,
                className = className,
                date = date,
                status = status,
                markedByName = teacherName,
                isDemo = false,
                updatedAt = System.currentTimeMillis()
            )
        }
        dao.upsertAttendance(records)
        val presentCount = statuses.values.count { it == "PRESENT" }
        val absentCount = statuses.values.count { it == "ABSENT" }
        val readable = formatReadableDate(date)
        val summary = "$teacherName marked $className on $readable: $presentCount Present, $absentCount Absent."
        dao.insertNotifications(
            listOf(
                NotificationEntity(
                    recipientRole = "PARENT",
                    title = if (absentCount > 0) "Attendance Alert: Present/Absent" else "Attendance Marked: Present",
                    body = summary,
                    category = "ATTENDANCE",
                    isRead = false,
                    isDemo = false
                ),
                NotificationEntity(
                    recipientRole = "STUDENT",
                    title = "Attendance Updated",
                    body = "Attendance for $className ($readable) has been saved by $teacherName.",
                    category = "ATTENDANCE",
                    isRead = false,
                    isDemo = false
                )
            )
        )
    }

    suspend fun addHomework(
        title: String,
        subject: String,
        className: String,
        dueDate: String,
        description: String,
        teacherName: String
    ) = withContext(Dispatchers.IO) {
        dao.insertHomework(
            HomeworkEntity(
                title = title.trim(),
                subject = subject.trim(),
                className = className.trim(),
                description = description.trim(),
                dueDate = dueDate.trim(),
                teacherName = teacherName,
                isDemo = false
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = "ALL",
                title = "New Homework: $subject",
                body = "$title for $className is due on $dueDate.",
                category = "HOMEWORK",
                isRead = false,
                isDemo = false
            )
        )
    }

    suspend fun deleteHomework(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteHomework(id)
    }

    suspend fun toggleHomeworkCompletion(studentId: String, homeworkId: Long, completed: Boolean) =
        withContext(Dispatchers.IO) {
            if (completed) {
                dao.markHomeworkCompleted(HomeworkCompletionEntity(studentId, homeworkId))
            } else {
                dao.unmarkHomeworkCompleted(studentId, homeworkId)
            }
        }

    suspend fun saveMarksForSubject(
        examTitle: String,
        subject: String,
        totalMarks: Int,
        entries: Map<String, Int>,
        teacherName: String
    ) = withContext(Dispatchers.IO) {
        val list = entries.map { (studentId, obtained) ->
            val clamped = obtained.coerceIn(0, totalMarks.coerceAtLeast(1))
            MarkEntity(
                studentId = studentId,
                subject = subject,
                examTitle = examTitle,
                obtainedMarks = clamped,
                totalMarks = totalMarks,
                grade = calculateLetterGrade(clamped, totalMarks),
                teacherName = teacherName,
                isDemo = false,
                updatedAt = System.currentTimeMillis()
            )
        }
        dao.upsertMarks(list)
        dao.insertNotifications(
            listOf(
                NotificationEntity(
                    recipientRole = "PARENT",
                    title = "Report Card Ready: $subject",
                    body = "$examTitle results for $subject have been published by $teacherName.",
                    category = "RESULTS",
                    isRead = false,
                    isDemo = false
                ),
                NotificationEntity(
                    recipientRole = "STUDENT",
                    title = "Report Card Ready: $subject",
                    body = "Your $examTitle score for $subject is now available in Results.",
                    category = "RESULTS",
                    isRead = false,
                    isDemo = false
                )
            )
        )
    }

    suspend fun addTimetableEntry(
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        subject: String,
        className: String,
        room: String,
        teacherName: String
    ) = withContext(Dispatchers.IO) {
        dao.insertTimetable(
            TimetableEntity(
                dayOfWeek = dayOfWeek,
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                subject = subject.trim(),
                teacherName = teacherName,
                className = className.trim(),
                room = room.trim(),
                isDemo = false
            )
        )
    }

    suspend fun deleteTimetableEntry(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteTimetable(id)
    }

    suspend fun postAnnouncement(
        title: String,
        message: String,
        targetRole: String,
        className: String,
        authorName: String
    ) = withContext(Dispatchers.IO) {
        dao.insertAnnouncement(
            AnnouncementEntity(
                title = title.trim(),
                message = message.trim(),
                authorName = authorName,
                targetRole = targetRole,
                className = className,
                isDemo = false
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = targetRole,
                title = "Announcement: ${title.trim()}",
                body = message.trim(),
                category = "GENERAL",
                isRead = false,
                isDemo = false
            )
        )
    }

    suspend fun deleteAnnouncement(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteAnnouncement(id)
    }

    suspend fun addOnlineClass(
        title: String,
        subject: String,
        className: String,
        scheduleTime: String,
        meetingCode: String,
        status: String,
        teacherName: String
    ) = withContext(Dispatchers.IO) {
        dao.insertOnlineClass(
            OnlineClassEntity(
                title = title.trim(),
                subject = subject.trim(),
                className = className.trim(),
                teacherName = teacherName,
                scheduleTime = scheduleTime.trim(),
                meetingCode = meetingCode.trim().uppercase(Locale.US),
                status = status,
                isDemo = false
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientRole = "STUDENT",
                title = "Online Class: $subject",
                body = "$title scheduled for $scheduleTime (Code: ${meetingCode.uppercase(Locale.US)}).",
                category = "CLASS",
                isRead = false,
                isDemo = false
            )
        )
    }

    suspend fun updateOnlineClassStatus(id: Long, status: String) = withContext(Dispatchers.IO) {
        dao.updateOnlineClassStatus(id, status)
    }

    suspend fun deleteOnlineClass(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteOnlineClass(id)
    }

    // Parent Actions
    suspend fun submitPaymentProof(
        voucher: FeeVoucherEntity,
        parentId: Long,
        senderName: String,
        senderNumber: String,
        transactionId: String,
        receiptPhotoPath: String
    ) = withContext(Dispatchers.IO) {
        val cleanTxn = transactionId.trim().uppercase(Locale.US)
        dao.insertPaymentProof(
            PaymentProofEntity(
                voucherId = voucher.id,
                voucherNo = voucher.voucherNo,
                studentId = voucher.studentId,
                parentId = parentId,
                senderName = senderName.trim(),
                senderNumber = senderNumber.trim(),
                transactionId = cleanTxn,
                receiptPhotoPath = receiptPhotoPath,
                status = "SUBMITTED",
                reviewReason = "",
                reviewedAt = 0L
            )
        )
        dao.updateFeeVoucherStatus(voucher.id, "PENDING_VERIFICATION")
        dao.insertNotification(
            NotificationEntity(
                recipientRole = "PARENT",
                title = "Payment Proof Submitted",
                body = "Voucher ${voucher.voucherNo} (TXN: $cleanTxn) is awaiting school verification.",
                category = "FEES",
                isRead = false,
                isDemo = false
            )
        )
    }

    suspend fun markNotificationRead(id: Long) = withContext(Dispatchers.IO) {
        dao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead(role: UserRole) = withContext(Dispatchers.IO) {
        dao.markAllNotificationsRead(role.dbValue)
    }

    suspend fun refreshTransportBus(bus: TransportBusEntity) = withContext(Dispatchers.IO) {
        val stops = bus.stopSequenceCsv.split("|").filter { it.isNotBlank() }
        if (stops.isEmpty()) return@withContext
        val nextIndex = (bus.activeStopIndex + 1) % stops.size
        val upcomingStop = if (nextIndex < stops.lastIndex) stops[nextIndex + 1] else "Smart Edu Campus"
        val remainingStops = (stops.lastIndex - nextIndex).coerceAtLeast(0)
        val eta = if (remainingStops == 0) 0 else remainingStops * 4 + 2
        val status = when {
            remainingStops == 0 -> "AT_SCHOOL"
            remainingStops == 1 -> "ARRIVING"
            else -> "EN_ROUTE"
        }
        val speed = if (remainingStops == 0) 0 else 28 + (nextIndex * 5) % 18
        dao.upsertTransportBus(
            bus.copy(
                activeStopIndex = nextIndex,
                currentStop = stops[nextIndex],
                nextStop = upcomingStop,
                etaMinutes = eta,
                speedKmh = speed,
                status = status,
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
    }

    // Idempotent Demo Seed (safe on both fresh installs and Phase 1 -> Phase 2 upgrades)
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getSchoolSettings() == null) {
            dao.upsertSchoolSettings(SchoolSettingsEntity())
        }

        // Ensure Demo Parent, Teacher, Student exist
        if (dao.getUserByIdentifierAndRole(AcademicDefaults.DEMO_PARENT_EMAIL, UserRole.PARENT.dbValue) == null) {
            val s = PasswordHasher.generateSalt()
            dao.insertUser(
                UserEntity(
                    role = UserRole.PARENT.dbValue,
                    identifier = AcademicDefaults.DEMO_PARENT_EMAIL,
                    fullName = "Tariq Khan (DEMO)",
                    detail = "Guardian of Aisha Khan",
                    phone = "+92 300 5550142",
                    linkedStudentId = AcademicDefaults.DEMO_STUDENT_ID,
                    passwordSalt = s,
                    passwordHash = PasswordHasher.hashPassword(AcademicDefaults.DEMO_PASSWORD_VALUE, s),
                    isDemo = true
                )
            )
        }
        if (dao.getUserByIdentifierAndRole(AcademicDefaults.DEMO_TEACHER_EMAIL, UserRole.TEACHER.dbValue) == null) {
            val s = PasswordHasher.generateSalt()
            dao.insertUser(
                UserEntity(
                    role = UserRole.TEACHER.dbValue,
                    identifier = AcademicDefaults.DEMO_TEACHER_EMAIL,
                    fullName = "Ms. Nadia Farooq (DEMO)",
                    detail = "Mathematics & Science",
                    phone = "+92 321 5550198",
                    linkedStudentId = "",
                    passwordSalt = s,
                    passwordHash = PasswordHasher.hashPassword(AcademicDefaults.DEMO_PASSWORD_VALUE, s),
                    isDemo = true
                )
            )
        }
        if (dao.getUserByIdentifierAndRole(AcademicDefaults.DEMO_STUDENT_ID, UserRole.STUDENT.dbValue) == null) {
            val s = PasswordHasher.generateSalt()
            dao.insertUser(
                UserEntity(
                    role = UserRole.STUDENT.dbValue,
                    identifier = AcademicDefaults.DEMO_STUDENT_ID,
                    fullName = "Aisha Khan",
                    detail = "Grade 8-A",
                    phone = "",
                    linkedStudentId = AcademicDefaults.DEMO_STUDENT_ID,
                    passwordSalt = s,
                    passwordHash = PasswordHasher.hashPassword(AcademicDefaults.DEMO_PASSWORD_VALUE, s),
                    isDemo = true
                )
            )
        }

        if (dao.countTeachers() == 0) {
            dao.insertTeacherRecords(
                listOf(
                    TeacherRecordEntity("TCH-001", "Ms. Nadia Farooq", AcademicDefaults.DEMO_TEACHER_EMAIL, "Mathematics", "Grade 8-A", "+92 321 5550198", true),
                    TeacherRecordEntity("TCH-002", "Mr. Kamran Ali", "kamran@smartedu.demo", "Science", "Grade 8-A", "+92 300 5550234", true),
                    TeacherRecordEntity("TCH-003", "Ms. Sana Mahmood", "sana@smartedu.demo", "English", "Grade 9-A", "+92 333 5550412", true),
                    TeacherRecordEntity("TCH-004", "Mr. Adeel Hassan", "adeel@smartedu.demo", "Computer Science", "Grade 9-A", "+92 345 5550891", true)
                )
            )
        }

        if (dao.countSchoolClasses() == 0) {
            dao.insertSchoolClasses(
                listOf(
                    SchoolClassEntity("Grade 8-A", "Section A", "Ms. Nadia Farooq", "Room 204", true),
                    SchoolClassEntity("Grade 9-A", "Section A", "Mr. Adeel Hassan", "Room 301", true)
                )
            )
        }

        if (dao.countStudents() == 0) {
            dao.insertStudentRecords(
                listOf(
                    StudentRecordEntity("SE-2026-001", "Aisha Khan", "Grade 8-A", "01", AcademicDefaults.DEMO_PARENT_EMAIL, true),
                    StudentRecordEntity("SE-2026-002", "Bilal Ahmed", "Grade 8-A", "02", "ahmed.parent@smartedu.demo", true),
                    StudentRecordEntity("SE-2026-003", "Sara Malik", "Grade 8-A", "03", "malik.parent@smartedu.demo", true),
                    StudentRecordEntity("SE-2026-004", "Omar Siddiqui", "Grade 8-A", "04", "siddiqui.parent@smartedu.demo", true),
                    StudentRecordEntity("SE-2026-005", "Zainab Tariq", "Grade 9-A", "01", "tariq.parent@smartedu.demo", true),
                    StudentRecordEntity("SE-2026-006", "Hamza Raza", "Grade 9-A", "02", "raza.parent@smartedu.demo", true)
                )
            )
        }

        if (dao.countAttendance() == 0) {
            val today = todayDateKey()
            val rows = mutableListOf<AttendanceEntity>()
            val demoStatuses = listOf("PRESENT", "PRESENT", "PRESENT", "ABSENT", "PRESENT", "PRESENT")
            for (dayOffset in 0 downTo -5) {
                val d = offsetDateKey(today, dayOffset)
                val statusForAisha = if (dayOffset == -2) "ABSENT" else "PRESENT"
                rows.add(AttendanceEntity(studentId = "SE-2026-001", className = "Grade 8-A", date = d, status = statusForAisha, markedByName = "Ms. Nadia Farooq", isDemo = true))
                rows.add(AttendanceEntity(studentId = "SE-2026-002", className = "Grade 8-A", date = d, status = demoStatuses[(kotlin.math.abs(dayOffset) + 1) % demoStatuses.size], markedByName = "Ms. Nadia Farooq", isDemo = true))
                rows.add(AttendanceEntity(studentId = "SE-2026-003", className = "Grade 8-A", date = d, status = "PRESENT", markedByName = "Ms. Nadia Farooq", isDemo = true))
                rows.add(AttendanceEntity(studentId = "SE-2026-004", className = "Grade 8-A", date = d, status = if (dayOffset == -1) "ABSENT" else "PRESENT", markedByName = "Ms. Nadia Farooq", isDemo = true))
                rows.add(AttendanceEntity(studentId = "SE-2026-005", className = "Grade 9-A", date = d, status = "PRESENT", markedByName = "Ms. Nadia Farooq", isDemo = true))
                rows.add(AttendanceEntity(studentId = "SE-2026-006", className = "Grade 9-A", date = d, status = if (dayOffset == -3) "ABSENT" else "PRESENT", markedByName = "Ms. Nadia Farooq", isDemo = true))
            }
            dao.upsertAttendance(rows)
        }

        if (dao.countHomework() == 0) {
            val now = System.currentTimeMillis()
            dao.insertHomeworkList(
                listOf(
                    HomeworkEntity(
                        title = "Linear Equations Worksheet",
                        subject = "Mathematics",
                        className = "Grade 8-A",
                        description = "Solve exercises 4.2 questions 1 to 12 in your notebook and show all steps clearly.",
                        dueDate = "04 Jan 2027",
                        teacherName = "Ms. Nadia Farooq",
                        isDemo = true,
                        createdAt = now - 3600_000L
                    ),
                    HomeworkEntity(
                        title = "Cell Structure Diagram",
                        subject = "Science",
                        className = "Grade 8-A",
                        description = "Draw and label plant and animal cells highlighting nucleus, mitochondria, and cell wall.",
                        dueDate = "06 Jan 2027",
                        teacherName = "Mr. Kamran Ali",
                        isDemo = true,
                        createdAt = now - 7200_000L
                    ),
                    HomeworkEntity(
                        title = "Summary Essay: Modern Communication",
                        subject = "English",
                        className = "Grade 8-A",
                        description = "Write a concise 250-word essay explaining how digital tools improve teamwork.",
                        dueDate = "08 Jan 2027",
                        teacherName = "Ms. Sana Mahmood",
                        isDemo = true,
                        createdAt = now - 10800_000L
                    ),
                    HomeworkEntity(
                        title = "Quadratic Formula Practice",
                        subject = "Mathematics",
                        className = "Grade 9-A",
                        description = "Complete problems 1 to 8 from Chapter 6 review section.",
                        dueDate = "05 Jan 2027",
                        teacherName = "Ms. Nadia Farooq",
                        isDemo = true,
                        createdAt = now - 14400_000L
                    )
                )
            )
        }

        if (dao.countMarks() == 0) {
            dao.upsertMarks(
                listOf(
                    MarkEntity(studentId = "SE-2026-001", subject = "Mathematics", examTitle = "Midterm Exam", obtainedMarks = 92, totalMarks = 100, grade = "A+", teacherName = "Ms. Nadia Farooq", isDemo = true),
                    MarkEntity(studentId = "SE-2026-001", subject = "Science", examTitle = "Midterm Exam", obtainedMarks = 86, totalMarks = 100, grade = "A", teacherName = "Mr. Kamran Ali", isDemo = true),
                    MarkEntity(studentId = "SE-2026-001", subject = "English", examTitle = "Midterm Exam", obtainedMarks = 88, totalMarks = 100, grade = "A", teacherName = "Ms. Sana Mahmood", isDemo = true),
                    MarkEntity(studentId = "SE-2026-001", subject = "Computer Science", examTitle = "Midterm Exam", obtainedMarks = 95, totalMarks = 100, grade = "A+", teacherName = "Mr. Adeel Hassan", isDemo = true),
                    MarkEntity(studentId = "SE-2026-001", subject = "Mathematics", examTitle = "Quiz 1", obtainedMarks = 18, totalMarks = 20, grade = "A+", teacherName = "Ms. Nadia Farooq", isDemo = true),
                    MarkEntity(studentId = "SE-2026-001", subject = "Science", examTitle = "Quiz 1", obtainedMarks = 17, totalMarks = 20, grade = "A", teacherName = "Mr. Kamran Ali", isDemo = true),
                    MarkEntity(studentId = "SE-2026-002", subject = "Mathematics", examTitle = "Midterm Exam", obtainedMarks = 78, totalMarks = 100, grade = "B", teacherName = "Ms. Nadia Farooq", isDemo = true),
                    MarkEntity(studentId = "SE-2026-003", subject = "Mathematics", examTitle = "Midterm Exam", obtainedMarks = 89, totalMarks = 100, grade = "A", teacherName = "Ms. Nadia Farooq", isDemo = true),
                    MarkEntity(studentId = "SE-2026-004", subject = "Mathematics", examTitle = "Midterm Exam", obtainedMarks = 64, totalMarks = 100, grade = "C", teacherName = "Ms. Nadia Farooq", isDemo = true),
                    MarkEntity(studentId = "SE-2026-005", subject = "Mathematics", examTitle = "Midterm Exam", obtainedMarks = 91, totalMarks = 100, grade = "A+", teacherName = "Ms. Nadia Farooq", isDemo = true),
                    MarkEntity(studentId = "SE-2026-006", subject = "Mathematics", examTitle = "Midterm Exam", obtainedMarks = 74, totalMarks = 100, grade = "B", teacherName = "Ms. Nadia Farooq", isDemo = true)
                )
            )
        }

        if (dao.countTimetable() == 0) {
            dao.insertTimetableList(
                listOf(
                    TimetableEntity(dayOfWeek = "Mon", startTime = "08:00 AM", endTime = "08:45 AM", subject = "Mathematics", teacherName = "Ms. Nadia Farooq", className = "Grade 8-A", room = "Room 204", isDemo = true),
                    TimetableEntity(dayOfWeek = "Mon", startTime = "08:50 AM", endTime = "09:35 AM", subject = "Science", teacherName = "Mr. Kamran Ali", className = "Grade 8-A", room = "Lab 1", isDemo = true),
                    TimetableEntity(dayOfWeek = "Mon", startTime = "10:00 AM", endTime = "10:45 AM", subject = "English", teacherName = "Ms. Sana Mahmood", className = "Grade 8-A", room = "Room 204", isDemo = true),
                    TimetableEntity(dayOfWeek = "Mon", startTime = "10:50 AM", endTime = "11:35 AM", subject = "Computer Science", teacherName = "Mr. Adeel Hassan", className = "Grade 8-A", room = "IT Lab", isDemo = true),
                    TimetableEntity(dayOfWeek = "Tue", startTime = "08:00 AM", endTime = "08:45 AM", subject = "English", teacherName = "Ms. Sana Mahmood", className = "Grade 8-A", room = "Room 204", isDemo = true),
                    TimetableEntity(dayOfWeek = "Tue", startTime = "08:50 AM", endTime = "09:35 AM", subject = "Mathematics", teacherName = "Ms. Nadia Farooq", className = "Grade 8-A", room = "Room 204", isDemo = true),
                    TimetableEntity(dayOfWeek = "Tue", startTime = "10:00 AM", endTime = "10:45 AM", subject = "History", teacherName = "Ms. Farah Naz", className = "Grade 8-A", room = "Room 108", isDemo = true),
                    TimetableEntity(dayOfWeek = "Wed", startTime = "08:00 AM", endTime = "08:45 AM", subject = "Science", teacherName = "Mr. Kamran Ali", className = "Grade 8-A", room = "Lab 1", isDemo = true),
                    TimetableEntity(dayOfWeek = "Wed", startTime = "08:50 AM", endTime = "09:35 AM", subject = "Computer Science", teacherName = "Mr. Adeel Hassan", className = "Grade 8-A", room = "IT Lab", isDemo = true),
                    TimetableEntity(dayOfWeek = "Thu", startTime = "08:00 AM", endTime = "08:45 AM", subject = "Mathematics", teacherName = "Ms. Nadia Farooq", className = "Grade 8-A", room = "Room 204", isDemo = true),
                    TimetableEntity(dayOfWeek = "Thu", startTime = "08:50 AM", endTime = "09:35 AM", subject = "History", teacherName = "Ms. Farah Naz", className = "Grade 8-A", room = "Room 108", isDemo = true),
                    TimetableEntity(dayOfWeek = "Fri", startTime = "08:00 AM", endTime = "08:45 AM", subject = "English", teacherName = "Ms. Sana Mahmood", className = "Grade 8-A", room = "Room 204", isDemo = true),
                    TimetableEntity(dayOfWeek = "Fri", startTime = "08:50 AM", endTime = "09:35 AM", subject = "Science", teacherName = "Mr. Kamran Ali", className = "Grade 8-A", room = "Lab 1", isDemo = true)
                )
            )
        }

        if (dao.countAnnouncements() == 0) {
            val now = System.currentTimeMillis()
            dao.insertAnnouncements(
                listOf(
                    AnnouncementEntity(
                        title = "Winter Term Parent-Teacher Meeting",
                        message = "Parents of Grade 8-A and Grade 9-A are invited to meet faculty this Saturday from 09:00 AM to 01:00 PM in the Main Auditorium.",
                        authorName = "Ms. Nadia Farooq",
                        targetRole = "PARENT",
                        className = "All Classes",
                        isDemo = true,
                        createdAt = now - 1800_000L
                    ),
                    AnnouncementEntity(
                        title = "Science Exhibition Registration Open",
                        message = "Students interested in presenting projects should submit their topic outline to Mr. Kamran Ali by Friday.",
                        authorName = "Mr. Kamran Ali",
                        targetRole = "ALL",
                        className = "Grade 8-A",
                        isDemo = true,
                        createdAt = now - 86400_000L
                    ),
                    AnnouncementEntity(
                        title = "Fee Submission Deadline Reminder",
                        message = "Please upload payment proof for the January 2027 tuition voucher before the 10th to avoid late surcharge.",
                        authorName = "Accounts Office",
                        targetRole = "PARENT",
                        className = "All Classes",
                        isDemo = true,
                        createdAt = now - 172800_000L
                    )
                )
            )
        }

        if (dao.countOnlineClasses() == 0) {
            val now = System.currentTimeMillis()
            dao.insertOnlineClasses(
                listOf(
                    OnlineClassEntity(
                        title = "Algebra Problem Solving Session",
                        subject = "Mathematics",
                        className = "Grade 8-A",
                        teacherName = "Ms. Nadia Farooq",
                        scheduleTime = "Live Now • 11:00 AM",
                        meetingCode = "EDU-MATH-8A",
                        status = "LIVE",
                        isDemo = true,
                        createdAt = now - 900_000L
                    ),
                    OnlineClassEntity(
                        title = "Microscopy & Cell Lab Walkthrough",
                        subject = "Science",
                        className = "Grade 8-A",
                        teacherName = "Mr. Kamran Ali",
                        scheduleTime = "Today • 02:30 PM",
                        meetingCode = "EDU-SCI-8A",
                        status = "UPCOMING",
                        isDemo = true,
                        createdAt = now - 3600_000L
                    ),
                    OnlineClassEntity(
                        title = "Essay Writing Workshop",
                        subject = "English",
                        className = "Grade 8-A",
                        teacherName = "Ms. Sana Mahmood",
                        scheduleTime = "Tomorrow • 10:00 AM",
                        meetingCode = "EDU-ENG-8A",
                        status = "UPCOMING",
                        isDemo = true,
                        createdAt = now - 7200_000L
                    )
                )
            )
        }

        if (dao.countFeeVouchers() == 0) {
            dao.insertFeeVouchers(
                listOf(
                    FeeVoucherEntity(
                        voucherNo = "FV-2027-0101",
                        studentId = "SE-2026-001",
                        title = "Tuition & Lab Fee",
                        month = "January 2027",
                        amount = 12500.0,
                        dueDate = "10 Jan 2027",
                        status = "UNPAID",
                        isDemo = true
                    ),
                    FeeVoucherEntity(
                        voucherNo = "FV-2026-1201",
                        studentId = "SE-2026-001",
                        title = "Transport Fee — Route 04",
                        month = "January 2027",
                        amount = 3200.0,
                        dueDate = "12 Jan 2027",
                        status = "UNPAID",
                        isDemo = true
                    ),
                    FeeVoucherEntity(
                        voucherNo = "FV-2026-1101",
                        studentId = "SE-2026-001",
                        title = "Tuition & Lab Fee",
                        month = "December 2026",
                        amount = 12500.0,
                        dueDate = "10 Dec 2026",
                        status = "PAID",
                        isDemo = true
                    )
                )
            )
        }

        if (dao.countNotifications() == 0) {
            val now = System.currentTimeMillis()
            dao.insertNotifications(
                listOf(
                    NotificationEntity(
                        recipientRole = "PARENT",
                        title = "Fee Due: January Voucher (DEMO)",
                        body = "Voucher FV-2027-0101 for Rs. 12,500 is ready. Tap Fees to upload payment proof.",
                        category = "FEES",
                        isRead = false,
                        isDemo = true,
                        createdAt = now - 1200_000L
                    ),
                    NotificationEntity(
                        recipientRole = "PARENT",
                        title = "School Bus Route 04 Departed",
                        body = "Bus SE-402 left Gulshan Block 7. Estimated arrival at Main Stop is 8 minutes.",
                        category = "TRANSPORT",
                        isRead = false,
                        isDemo = true,
                        createdAt = now - 2400_000L
                    ),
                    NotificationEntity(
                        recipientRole = "ALL",
                        title = "Report Card Ready (DEMO)",
                        body = "Midterm Exam results have been published across core subjects.",
                        category = "RESULTS",
                        isRead = false,
                        isDemo = true,
                        createdAt = now - 3600_000L
                    ),
                    NotificationEntity(
                        recipientRole = "TEACHER",
                        title = "Attendance Reminder (DEMO)",
                        body = "Please verify today's attendance roll for Grade 8-A and Grade 9-A.",
                        category = "ATTENDANCE",
                        isRead = false,
                        isDemo = true,
                        createdAt = now - 4200_000L
                    )
                )
            )
        }

        if (dao.countTransportBuses() == 0) {
            dao.upsertTransportBus(
                TransportBusEntity(
                    routeId = "ROUTE-04",
                    routeName = "North Campus Express",
                    busNumber = "SE-402",
                    driverName = "Mr. Rashid Mahmood",
                    driverPhone = "+92 300 5550911",
                    currentStop = "Civic Center",
                    nextStop = "University Road Stop",
                    etaMinutes = 8,
                    speedKmh = 34,
                    status = "EN_ROUTE",
                    stopSequenceCsv = "Gulshan Block 7|Civic Center|University Road Stop|Park Avenue Gate|Smart Edu Campus",
                    activeStopIndex = 1,
                    isDemo = true
                )
            )
        }
    }
}
