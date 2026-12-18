package org.dflib.parquet.write;

import dev.hardwood.metadata.LogicalType;
import dev.hardwood.metadata.PhysicalType;
import dev.hardwood.metadata.RepetitionType;
import dev.hardwood.schema.FileSchema;

/**
 * Compiles a DFLib DataFrame schema into a Hardwood {@link FileSchema}.
 *
 * @since 2.0.0
 */
public class SchemaCompiler {

    private static final String DEFAULT_NAME = "DataFrame";

    private final WriteConfiguration writeConfiguration;

    public SchemaCompiler(WriteConfiguration writeConfiguration) {
        this.writeConfiguration = writeConfiguration;
    }

    public FileSchema compileSchema(DataFrameSchema dataFrameSchema) {

        FileSchema.Builder builder = FileSchema.builder(DEFAULT_NAME);
        for (ColumnMeta column : dataFrameSchema.getColumns()) {
            addColumn(builder, column);
        }

        return builder.build();
    }

    private void addColumn(FileSchema.Builder builder, ColumnMeta column) {

        String name = column.getColumnName();

        if (column.isEnum()) {
            builder.primitive(name, LogicalType.enumType(), RepetitionType.OPTIONAL);
            return;
        }

        // Primitive DFLib columns can not contain nulls, and are stored as "required" Parquet fields
        RepetitionType optional = RepetitionType.OPTIONAL;
        RepetitionType required = RepetitionType.REQUIRED;

        switch (column.getInferredTypeName()) {

            case "int" -> builder.primitive(name, PhysicalType.INT32, required);
            case "java.lang.Integer" -> builder.primitive(name, PhysicalType.INT32, optional);

            case "long" -> builder.primitive(name, PhysicalType.INT64, required);
            case "java.lang.Long" -> builder.primitive(name, PhysicalType.INT64, optional);

            case "java.lang.Byte" -> builder.primitive(name, LogicalType.intType(8, true), optional);
            case "java.lang.Short" -> builder.primitive(name, LogicalType.intType(16, true), optional);

            case "java.lang.Float" -> builder.primitive(name, PhysicalType.FLOAT, optional);

            case "double" -> builder.primitive(name, PhysicalType.DOUBLE, required);
            case "java.lang.Double" -> builder.primitive(name, PhysicalType.DOUBLE, optional);

            case "boolean" -> builder.primitive(name, PhysicalType.BOOLEAN, required);
            case "java.lang.Boolean" -> builder.primitive(name, PhysicalType.BOOLEAN, optional);

            case "java.lang.String" -> builder.primitive(name, LogicalType.string(), optional);

            case "java.util.UUID" -> builder.primitive(name, LogicalType.uuid(), optional);

            case "java.time.LocalDate" -> builder.primitive(name, LogicalType.date(), optional);

            case "java.time.LocalTime" -> builder.primitive(name, LogicalType.time(false, timeUnit()), optional);
            case "java.time.LocalDateTime" -> builder.primitive(name, LogicalType.timestamp(false, timeUnit()), optional);
            case "java.time.Instant" -> builder.primitive(name, LogicalType.timestamp(true, timeUnit()), optional);

            case "java.math.BigDecimal" -> decimal(builder, name);

            default -> throw new IllegalArgumentException(
                    column.getInferredTypeName() + " not supported in Parquet");
        }
    }

    private void decimal(FileSchema.Builder builder, String name) {

        DecimalConfig config = writeConfiguration.decimalConfig();
        if (config == null) {
            throw new IllegalStateException(
                    "If BigDecimal is used, a decimal configuration must be provided in the setup of ParquetSaver");
        }

        PhysicalType type = config.precision() <= 9
                ? PhysicalType.INT32
                : config.precision() <= 18 ? PhysicalType.INT64 : PhysicalType.BYTE_ARRAY;

        builder.primitive(name, LogicalType.decimal(config.precision(), config.scale()), RepetitionType.OPTIONAL,
                b -> b.physicalType(type));
    }

    private LogicalType.TimeUnit timeUnit() {
        return switch (writeConfiguration.timeUnit()) {
            case MILLIS -> LogicalType.TimeUnit.MILLIS;
            case MICROS -> LogicalType.TimeUnit.MICROS;
            case NANOS -> LogicalType.TimeUnit.NANOS;
        };
    }
}
