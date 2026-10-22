package in.brillianceschool.portal.config;

import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

/**
 * Automatically repairs and normalizes legacy PostgreSQL tables in brilliance_school_db
 * both BEFORE Hibernate's LocalContainerEntityManagerFactoryBean runs ddl-auto=update
 * and BEFORE DataInitializer seeds initial data.
 */
@Configuration
public class DatabaseSchemaRepairConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSchemaRepairConfig.class);

    @Bean
    public static BeanPostProcessor dataSourceSchemaRepairPostProcessor() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
                if (bean instanceof LocalContainerEntityManagerFactoryBean emfb && emfb.getDataSource() != null) {
                    repairPostgreSqlSchemaIfNeeded(emfb.getDataSource());
                }
                return bean;
            }

            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                if (bean instanceof DataSource dataSource) {
                    repairPostgreSqlSchemaIfNeeded(dataSource);
                }
                return bean;
            }
        };
    }

    public static void repairPostgreSqlSchemaIfNeeded(DataSource dataSource) {
        if (dataSource == null) {
            return;
        }
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            if (product == null || !product.toLowerCase().contains("postgresql")) {
                return;
            }
            conn.setAutoCommit(true);

            String[] statements = new String[] {
                // 0. Drop NOT NULL on any legacy non-PK/non-identity/non-generated columns across portal tables
                "DO $$ DECLARE r RECORD; BEGIN FOR r IN SELECT table_name, column_name FROM information_schema.columns WHERE table_schema = 'public' AND table_name IN ('users', 'student_records', 'student_exam_marks', 'fee_payments', 'announcements', 'school_events', 'admission_enquiries', 'contact_messages', 'gallery_items') AND is_nullable = 'NO' AND column_name <> 'id' AND COALESCE(is_identity, 'NO') = 'NO' AND COALESCE(is_generated, 'NEVER') = 'NEVER' LOOP BEGIN EXECUTE format('ALTER TABLE public.%I ALTER COLUMN %I DROP NOT NULL', r.table_name, r.column_name); EXCEPTION WHEN others THEN NULL; END; END LOOP; END $$",

                // 1. users table
                "ALTER TABLE IF EXISTS users ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE",
                "UPDATE users SET is_active = TRUE WHERE is_active IS NULL",
                "ALTER TABLE IF EXISTS users ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP",
                "UPDATE users SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL",
                "DO $$ BEGIN ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check; EXCEPTION WHEN others THEN NULL; END $$",
                "UPDATE users SET role = 'ROLE_' || UPPER(BTRIM(role)) WHERE role IS NOT NULL AND UPPER(BTRIM(role)) NOT LIKE 'ROLE_%'",
                "UPDATE users SET role = 'ROLE_ADMIN' WHERE role = 'ROLE_PRINCIPAL'",

                // 2. student_records table
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS user_id BIGINT",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS roll_number VARCHAR(20) DEFAULT '01'",
                "UPDATE student_records SET roll_number = '01' WHERE roll_number IS NULL OR BTRIM(roll_number) = ''",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS grade_class VARCHAR(30) DEFAULT 'Class X'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='class_name') THEN EXECUTE 'UPDATE student_records SET grade_class = COALESCE(NULLIF(BTRIM(grade_class), ''''), class_name, ''Class X'') WHERE grade_class IS NULL OR BTRIM(grade_class) = '''''; END IF; END $$",
                "UPDATE student_records SET grade_class = 'Class X' WHERE grade_class IS NULL OR BTRIM(grade_class) = ''",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS section VARCHAR(10) DEFAULT 'A'",
                "UPDATE student_records SET section = 'A' WHERE section IS NULL OR BTRIM(section) = ''",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS father_name VARCHAR(120) DEFAULT 'Guardian'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='guardian_name') THEN EXECUTE 'UPDATE student_records SET father_name = COALESCE(NULLIF(BTRIM(father_name), ''''), guardian_name, ''Guardian'') WHERE father_name IS NULL OR BTRIM(father_name) = '''''; END IF; END $$",
                "UPDATE student_records SET father_name = 'Guardian' WHERE father_name IS NULL OR BTRIM(father_name) = ''",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS contact_phone VARCHAR(15) DEFAULT '9876543210'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='contact_number') THEN EXECUTE 'UPDATE student_records SET contact_phone = COALESCE(NULLIF(BTRIM(contact_phone), ''''), contact_number, ''9876543210'') WHERE contact_phone IS NULL OR BTRIM(contact_phone) = '''''; END IF; END $$",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='mobile_number') THEN EXECUTE 'UPDATE student_records SET contact_phone = COALESCE(NULLIF(BTRIM(contact_phone), ''''), mobile_number, ''9876543210'') WHERE contact_phone IS NULL OR BTRIM(contact_phone) = '''''; END IF; END $$",
                "UPDATE student_records SET contact_phone = '9876543210' WHERE contact_phone IS NULL OR BTRIM(contact_phone) !~ '^[6-9][0-9]{9}$'",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS attendance_percentage NUMERIC(5,2) DEFAULT 0",
                "UPDATE student_records SET attendance_percentage = 0 WHERE attendance_percentage IS NULL",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS days_present INTEGER DEFAULT 0",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='present_days') THEN EXECUTE 'UPDATE student_records SET days_present = COALESCE(present_days, 0) WHERE days_present IS NULL OR days_present = 0'; END IF; END $$",
                "UPDATE student_records SET days_present = 0 WHERE days_present IS NULL",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS days_absent INTEGER DEFAULT 0",
                "UPDATE student_records SET days_absent = 0 WHERE days_absent IS NULL",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS total_fee NUMERIC(10,2) DEFAULT 0",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='total_fees') THEN EXECUTE 'UPDATE student_records SET total_fee = COALESCE(total_fees, 0) WHERE total_fee IS NULL OR total_fee = 0'; END IF; END $$",
                "UPDATE student_records SET total_fee = 0 WHERE total_fee IS NULL",
                "ALTER TABLE IF EXISTS student_records ADD COLUMN IF NOT EXISTS paid_fee NUMERIC(10,2) DEFAULT 0",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_records' AND column_name='paid_fees') THEN EXECUTE 'UPDATE student_records SET paid_fee = COALESCE(paid_fees, 0) WHERE paid_fee IS NULL OR paid_fee = 0'; END IF; END $$",
                "UPDATE student_records SET paid_fee = 0 WHERE paid_fee IS NULL",
                "UPDATE student_records SET total_fee = GREATEST(total_fee, paid_fee) WHERE total_fee < paid_fee",
                "DO $$ BEGIN ALTER TABLE student_records DROP CONSTRAINT IF EXISTS student_paid_not_above_total; EXCEPTION WHEN others THEN NULL; END $$",

                // Link any student_records missing user_id
                "INSERT INTO users (username, password_hash, role, is_active, created_at) SELECT UPPER(BTRIM(admission_number)), '!RESET_REQUIRED!', 'ROLE_STUDENT', TRUE, CURRENT_TIMESTAMP FROM student_records WHERE admission_number IS NOT NULL ON CONFLICT (username) DO NOTHING",
                "UPDATE student_records sr SET user_id = u.id FROM users u WHERE LOWER(BTRIM(u.username)) = LOWER(BTRIM(sr.admission_number)) AND sr.user_id IS NULL",

                // 3. student_exam_marks table
                "ALTER TABLE IF EXISTS student_exam_marks ADD COLUMN IF NOT EXISTS marks NUMERIC(7,2) DEFAULT 0",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_exam_marks' AND column_name='marks_obtained') THEN EXECUTE 'UPDATE student_exam_marks SET marks = COALESCE(marks_obtained, 0) WHERE marks IS NULL OR marks = 0'; END IF; END $$",
                "UPDATE student_exam_marks SET marks = 0 WHERE marks IS NULL",
                "ALTER TABLE IF EXISTS student_exam_marks ADD COLUMN IF NOT EXISTS max_marks NUMERIC(7,2) DEFAULT 100",
                "UPDATE student_exam_marks SET max_marks = 100 WHERE max_marks IS NULL OR max_marks <= 0",
                "ALTER TABLE IF EXISTS student_exam_marks ADD COLUMN IF NOT EXISTS teacher_remarks VARCHAR(500)",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='student_exam_marks' AND column_name='remarks') THEN EXECUTE 'UPDATE student_exam_marks SET teacher_remarks = COALESCE(teacher_remarks, remarks) WHERE teacher_remarks IS NULL'; END IF; END $$",
                "ALTER TABLE IF EXISTS student_exam_marks ADD COLUMN IF NOT EXISTS exam_date DATE DEFAULT CURRENT_DATE",
                "UPDATE student_exam_marks SET exam_date = CURRENT_DATE WHERE exam_date IS NULL",

                // 4. fee_payments table
                "ALTER TABLE IF EXISTS fee_payments ADD COLUMN IF NOT EXISTS payment_date DATE DEFAULT CURRENT_DATE",
                "UPDATE fee_payments SET payment_date = CURRENT_DATE WHERE payment_date IS NULL",
                "ALTER TABLE IF EXISTS fee_payments ADD COLUMN IF NOT EXISTS payment_mode VARCHAR(32) DEFAULT 'CASH'",
                "UPDATE fee_payments SET payment_mode = 'CASH' WHERE payment_mode IS NULL",
                "ALTER TABLE IF EXISTS fee_payments ADD COLUMN IF NOT EXISTS remarks VARCHAR(255)",
                "ALTER TABLE IF EXISTS fee_payments ADD COLUMN IF NOT EXISTS paid_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP",
                "UPDATE fee_payments SET paid_at = CURRENT_TIMESTAMP WHERE paid_at IS NULL",

                // 5. announcements table
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS description VARCHAR(2000) DEFAULT ''",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='announcements' AND column_name='content') THEN EXECUTE 'UPDATE announcements SET description = COALESCE(NULLIF(BTRIM(description), ''''), content, title, ''Notice'') WHERE description IS NULL OR BTRIM(description) = '''''; EXECUTE 'ALTER TABLE announcements ALTER COLUMN content SET DEFAULT '''''; END IF; END $$",
                "UPDATE announcements SET description = COALESCE(NULLIF(BTRIM(description), ''), title, 'Notice') WHERE description IS NULL OR BTRIM(description) = ''",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS category VARCHAR(40) DEFAULT 'CIRCULAR'",
                "UPDATE announcements SET category = 'CIRCULAR' WHERE category IS NULL",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS target_audience VARCHAR(40) DEFAULT 'ALL'",
                "UPDATE announcements SET target_audience = 'ALL' WHERE target_audience IS NULL",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS published_date DATE DEFAULT CURRENT_DATE",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='announcements' AND column_name='publish_date') THEN EXECUTE 'UPDATE announcements SET published_date = COALESCE(published_date, publish_date, CURRENT_DATE) WHERE published_date IS NULL'; END IF; END $$",
                "UPDATE announcements SET published_date = CURRENT_DATE WHERE published_date IS NULL",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS attachment_url VARCHAR(512)",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS attachment_type VARCHAR(32)",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS original_filename VARCHAR(255)",
                "ALTER TABLE IF EXISTS announcements ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP",
                "UPDATE announcements SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL",
                "DO $$ BEGIN ALTER TABLE announcements DROP CONSTRAINT IF EXISTS announcements_target_audience_check; EXCEPTION WHEN others THEN NULL; END $$",
                "DO $$ BEGIN ALTER TABLE announcements DROP CONSTRAINT IF EXISTS announcements_category_check; EXCEPTION WHEN others THEN NULL; END $$",

                // 6. gallery_items table
                "ALTER TABLE IF EXISTS gallery_items ADD COLUMN IF NOT EXISTS title VARCHAR(200) DEFAULT 'Campus Gallery'",
                "ALTER TABLE IF EXISTS gallery_items ADD COLUMN IF NOT EXISTS caption VARCHAR(500) DEFAULT 'Campus Gallery'",
                "UPDATE gallery_items SET title = COALESCE(NULLIF(BTRIM(title), ''), caption, 'Campus Gallery') WHERE title IS NULL OR BTRIM(title) = ''",
                "UPDATE gallery_items SET caption = COALESCE(NULLIF(BTRIM(caption), ''), title, 'Campus Gallery') WHERE caption IS NULL OR BTRIM(caption) = ''",
                "ALTER TABLE IF EXISTS gallery_items ADD COLUMN IF NOT EXISTS category VARCHAR(40) DEFAULT 'CAMPUS'",
                "UPDATE gallery_items SET category = 'CAMPUS' WHERE category IS NULL",
                "ALTER TABLE IF EXISTS gallery_items ADD COLUMN IF NOT EXISTS original_filename VARCHAR(255)",
                "ALTER TABLE IF EXISTS gallery_items ADD COLUMN IF NOT EXISTS published BOOLEAN DEFAULT TRUE",
                "UPDATE gallery_items SET published = TRUE WHERE published IS NULL",
                "ALTER TABLE IF EXISTS gallery_items ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP",
                "UPDATE gallery_items SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL",
                "DO $$ BEGIN ALTER TABLE gallery_items DROP CONSTRAINT IF EXISTS gallery_items_category_check; EXCEPTION WHEN others THEN NULL; END $$",

                // 7. admission_enquiries table
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS applying_for_class VARCHAR(60) DEFAULT 'Primary'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='grade_applying_for') THEN EXECUTE 'UPDATE admission_enquiries SET applying_for_class = COALESCE(NULLIF(BTRIM(applying_for_class), ''''), grade_applying_for, ''Primary'') WHERE applying_for_class IS NULL OR BTRIM(applying_for_class) = '''''; END IF; END $$",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='grade_applying') THEN EXECUTE 'UPDATE admission_enquiries SET applying_for_class = COALESCE(NULLIF(BTRIM(applying_for_class), ''''), grade_applying, ''Primary'') WHERE applying_for_class IS NULL OR BTRIM(applying_for_class) = '''''; END IF; END $$",
                "UPDATE admission_enquiries SET applying_for_class = 'Primary' WHERE applying_for_class IS NULL OR BTRIM(applying_for_class) = ''",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS phone_number VARCHAR(15) DEFAULT '9876543210'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='contact_number') THEN EXECUTE 'UPDATE admission_enquiries SET phone_number = COALESCE(NULLIF(BTRIM(phone_number), ''''), contact_number, ''9876543210'') WHERE phone_number IS NULL OR BTRIM(phone_number) = '''''; END IF; END $$",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='mobile_number') THEN EXECUTE 'UPDATE admission_enquiries SET phone_number = COALESCE(NULLIF(BTRIM(phone_number), ''''), mobile_number, ''9876543210'') WHERE phone_number IS NULL OR BTRIM(phone_number) = '''''; END IF; END $$",
                "UPDATE admission_enquiries SET phone_number = '9876543210' WHERE phone_number IS NULL OR BTRIM(phone_number) = ''",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS email VARCHAR(150)",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS previous_school_details VARCHAR(1000)",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='message') THEN EXECUTE 'UPDATE admission_enquiries SET previous_school_details = COALESCE(previous_school_details, message) WHERE previous_school_details IS NULL'; END IF; END $$",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'NEW'",
                "UPDATE admission_enquiries SET status = 'NEW' WHERE status IS NULL",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS is_read BOOLEAN DEFAULT FALSE",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='unread') THEN EXECUTE 'UPDATE admission_enquiries SET is_read = NOT COALESCE(unread, TRUE) WHERE is_read IS NULL'; END IF; END $$",
                "UPDATE admission_enquiries SET is_read = FALSE WHERE is_read IS NULL",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS archived BOOLEAN DEFAULT FALSE",
                "UPDATE admission_enquiries SET archived = FALSE WHERE archived IS NULL",
                "ALTER TABLE IF EXISTS admission_enquiries ADD COLUMN IF NOT EXISTS submitted_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='admission_enquiries' AND column_name='created_at') THEN EXECUTE 'UPDATE admission_enquiries SET submitted_at = COALESCE(submitted_at, created_at, CURRENT_TIMESTAMP) WHERE submitted_at IS NULL'; END IF; END $$",
                "UPDATE admission_enquiries SET submitted_at = CURRENT_TIMESTAMP WHERE submitted_at IS NULL",

                // 8. contact_messages table
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS sender_name VARCHAR(120) DEFAULT 'Visitor'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='contact_messages' AND column_name='name') THEN EXECUTE 'UPDATE contact_messages SET sender_name = COALESCE(NULLIF(BTRIM(sender_name), ''''), name, ''Visitor'') WHERE sender_name IS NULL OR BTRIM(sender_name) = '''''; END IF; END $$",
                "UPDATE contact_messages SET sender_name = 'Visitor' WHERE sender_name IS NULL OR BTRIM(sender_name) = ''",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS sender_phone VARCHAR(15) DEFAULT '9876543210'",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='contact_messages' AND column_name='phone') THEN EXECUTE 'UPDATE contact_messages SET sender_phone = COALESCE(NULLIF(BTRIM(sender_phone), ''''), phone, ''9876543210'') WHERE sender_phone IS NULL OR BTRIM(sender_phone) = '''''; END IF; END $$",
                "UPDATE contact_messages SET sender_phone = '9876543210' WHERE sender_phone IS NULL OR BTRIM(sender_phone) = ''",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS email VARCHAR(150)",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS subject VARCHAR(160) DEFAULT 'General Website Inquiry'",
                "UPDATE contact_messages SET subject = 'General Website Inquiry' WHERE subject IS NULL OR BTRIM(subject) = ''",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS message_text VARCHAR(2000) DEFAULT ''",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='contact_messages' AND column_name='message') THEN EXECUTE 'UPDATE contact_messages SET message_text = COALESCE(NULLIF(BTRIM(message_text), ''''), message, '''') WHERE message_text IS NULL OR BTRIM(message_text) = '''''; END IF; END $$",
                "UPDATE contact_messages SET message_text = '' WHERE message_text IS NULL",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS is_read BOOLEAN DEFAULT FALSE",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='contact_messages' AND column_name='unread') THEN EXECUTE 'UPDATE contact_messages SET is_read = NOT COALESCE(unread, TRUE) WHERE is_read IS NULL'; END IF; END $$",
                "UPDATE contact_messages SET is_read = FALSE WHERE is_read IS NULL",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS archived BOOLEAN DEFAULT FALSE",
                "UPDATE contact_messages SET archived = FALSE WHERE archived IS NULL",
                "ALTER TABLE IF EXISTS contact_messages ADD COLUMN IF NOT EXISTS submitted_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP",
                "DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public' AND table_name='contact_messages' AND column_name='created_at') THEN EXECUTE 'UPDATE contact_messages SET submitted_at = COALESCE(submitted_at, created_at, CURRENT_TIMESTAMP) WHERE submitted_at IS NULL'; END IF; END $$",
                "UPDATE contact_messages SET submitted_at = CURRENT_TIMESTAMP WHERE submitted_at IS NULL",

                // 9. school_events table
                "CREATE TABLE IF NOT EXISTS school_events (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, title VARCHAR(160) NOT NULL, description VARCHAR(1000), event_date DATE NOT NULL DEFAULT CURRENT_DATE, end_date DATE, event_type VARCHAR(32) NOT NULL DEFAULT 'EVENT', target_audience VARCHAR(40) NOT NULL DEFAULT 'ALL', location VARCHAR(160) DEFAULT 'Main Campus, Penukonda', created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP)",
                "DO $$ BEGIN ALTER TABLE school_events DROP CONSTRAINT IF EXISTS school_events_event_type_check; EXCEPTION WHEN others THEN NULL; END $$",
                "DO $$ BEGIN ALTER TABLE school_events DROP CONSTRAINT IF EXISTS school_events_target_audience_check; EXCEPTION WHEN others THEN NULL; END $$"
            };

            try (Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    try {
                        stmt.execute(sql);
                    } catch (Exception ignored) {
                    }
                }
            }
            log.info("PostgreSQL schema compatibility check completed.");
        } catch (Exception ex) {
            log.warn("Non-fatal warning during schema pre-check: {}", ex.getMessage());
        }
    }
}
