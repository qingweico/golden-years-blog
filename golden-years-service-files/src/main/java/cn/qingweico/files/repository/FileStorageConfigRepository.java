package cn.qingweico.files.repository;

import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.model.FileUploadOptions.StorageOption;
import cn.qingweico.files.model.FileUploadRule;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FileStorageConfigRepository {
    private static final String STORAGE_COLUMNS = "code, name, provider, local_directory, endpoint, bucket, "
            + "public_base_url, object_prefix, group_by_date, enabled_upload, update_time";
    private static final String STORAGE_SELECT = "SELECT " + STORAGE_COLUMNS
            + ", access_key_id, access_key_secret FROM gy_file_storage_type WHERE code = ?";
    private static final String LOCATION_IN_USE = "EXISTS (SELECT 1 FROM gy_file_manage f WHERE f.storage = t.code "
            + "AND (t.provider <> 'local' OR f.status <> 'failed'))";
    private static final String RULE_SELECT = "SELECT code, name, storage_code, enabled, check_size, min_size_kb, "
            + "max_size_kb, min_size_message, max_size_message, check_suffix, suffixes, suffix_message, update_time "
            + "FROM gy_file_storage_rule";
    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;
    private final RowMapper<FileStorageType> storageMapper = new BeanPropertyRowMapper<>(FileStorageType.class);
    private final RowMapper<StorageOption> optionMapper = new BeanPropertyRowMapper<>(StorageOption.class);
    private final RowMapper<FileUploadRule> ruleMapper = new BeanPropertyRowMapper<>(FileUploadRule.class);

    public FileStorageConfigRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.named = new NamedParameterJdbcTemplate(jdbc);
    }

    public FileStorageType findStorage(String code) {
        return jdbc.query(STORAGE_SELECT, storageMapper, code).stream().findFirst().orElse(null);
    }

    public FileStorageType lockStorage(String code) {
        return jdbc.query(STORAGE_SELECT + " FOR UPDATE", storageMapper, code).stream().findFirst().orElse(null);
    }

    public List<StorageOption> listStorages() {
        return jdbc.query("SELECT code, name, provider, enabled_upload FROM gy_file_storage_type ORDER BY code", optionMapper);
    }

    public List<FileStorageType> listStorageTypes() {
        return jdbc.query("SELECT " + STORAGE_COLUMNS + ", "
                + "(COALESCE(access_key_id, '') <> '' AND COALESCE(access_key_secret, '') <> '') AS credentials_configured, "
                + "EXISTS (SELECT 1 FROM gy_file_manage f WHERE f.storage = t.code) AS in_use, "
                + LOCATION_IN_USE + " AS location_in_use "
                + "FROM gy_file_storage_type t ORDER BY t.create_time, t.code", storageMapper);
    }

    public boolean locationInUse(String code) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT " + LOCATION_IN_USE
                + " FROM gy_file_storage_type t WHERE t.code = ?", Boolean.class, code));
    }

    public boolean hasFiles(String code) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM gy_file_manage WHERE storage = ?)", Boolean.class, code));
    }

    public void addStorage(FileStorageType type) {
        named.update("INSERT INTO gy_file_storage_type (code, name, provider, local_directory, endpoint, bucket, "
                        + "access_key_id, access_key_secret, public_base_url, object_prefix, group_by_date, enabled_upload) "
                        + "VALUES (:code, :name, :provider, :localDirectory, :endpoint, :bucket, :accessKeyId, "
                        + ":accessKeySecret, :publicBaseUrl, :objectPrefix, :groupByDate, :enabledUpload)",
                new BeanPropertySqlParameterSource(type));
    }

    public void updateStorage(FileStorageType type) {
        named.update("UPDATE gy_file_storage_type SET name = :name, local_directory = :localDirectory, "
                        + "endpoint = :endpoint, bucket = :bucket, access_key_id = :accessKeyId, "
                        + "access_key_secret = :accessKeySecret, public_base_url = :publicBaseUrl, "
                        + "object_prefix = :objectPrefix, group_by_date = :groupByDate, enabled_upload = :enabledUpload "
                        + "WHERE code = :code", new BeanPropertySqlParameterSource(type));
    }

    public void removeStorage(String code) {
        jdbc.update("DELETE FROM gy_file_storage_type WHERE code = ?", code);
    }

    public FileUploadRule findRule(String purpose) {
        return jdbc.query(RULE_SELECT + " WHERE code = ?", ruleMapper, purpose).stream().findFirst().orElse(null);
    }

    public List<FileUploadRule> listRules() {
        return jdbc.query(RULE_SELECT + " ORDER BY create_time, code", ruleMapper);
    }

    public List<FileUploadRule> rulesForStorage(String code) {
        return jdbc.query(RULE_SELECT + " WHERE storage_code = ?", ruleMapper, code);
    }

    public void addRule(FileUploadRule rule) {
        named.update("INSERT INTO gy_file_storage_rule (code, name, storage_code, enabled, check_size, min_size_kb, "
                        + "max_size_kb, min_size_message, max_size_message, check_suffix, suffixes, suffix_message) "
                        + "VALUES (:code, :name, :storageCode, :enabled, :checkSize, :minSizeKb, :maxSizeKb, "
                        + ":minSizeMessage, :maxSizeMessage, :checkSuffix, :suffixes, :suffixMessage)",
                new BeanPropertySqlParameterSource(rule));
    }

    public int updateRule(FileUploadRule rule) {
        return named.update("UPDATE gy_file_storage_rule SET name = :name, storage_code = :storageCode, "
                        + "enabled = :enabled, check_size = :checkSize, min_size_kb = :minSizeKb, max_size_kb = :maxSizeKb, "
                        + "min_size_message = :minSizeMessage, max_size_message = :maxSizeMessage, "
                        + "check_suffix = :checkSuffix, suffixes = :suffixes, suffix_message = :suffixMessage "
                        + "WHERE code = :code", new BeanPropertySqlParameterSource(rule));
    }

    public void removeRule(String code) {
        jdbc.update("DELETE FROM gy_file_storage_rule WHERE code = ?", code);
    }
}
