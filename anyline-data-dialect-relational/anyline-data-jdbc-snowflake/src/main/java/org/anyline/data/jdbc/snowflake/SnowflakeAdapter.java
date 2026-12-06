/*
 * Copyright 2006-2026 DeepBit Co.,Ltd. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package org.anyline.data.jdbc.snowflake;

import org.anyline.annotation.AnylineComponent;
import org.anyline.data.adapter.function.SystemFunctionFactory;
import org.anyline.data.jdbc.adapter.JDBCAdapter;
import org.anyline.data.jdbc.adapter.init.AbstractJDBCAdapter;
import org.anyline.data.run.Run;
import org.anyline.data.runtime.DataRuntime;
import org.anyline.metadata.Column;
import org.anyline.metadata.type.DatabaseType;

/**
 * Snowflake<br/>
 * 参考 https://docs.snowflake.com/en/sql-reference/<br/>
 * 层级: database.schema.table(catalog=database), 标识符用双引号(不区分大小写时标识符会被转成大写), 分页 LIMIT n OFFSET m
 */
@AnylineComponent("anyline.data.jdbc.adapter.snowflake")
public class SnowflakeAdapter extends AbstractJDBCAdapter implements JDBCAdapter {
    public DatabaseType type() {
        return DatabaseType.Snowflake;
    }

    public SnowflakeAdapter() {
        super();
        //Snowflake 标识符用双引号(不加引号时会被转成大写)
        delimiterFr = "\"";
        delimiterTo = "\"";
        for(SnowflakeTypeMetadataAlias alias : SnowflakeTypeMetadataAlias.values()) {
            clear(alias);
        }
        for(SnowflakeTypeMetadataAlias alias : SnowflakeTypeMetadataAlias.values()) {
            reg(alias);
            alias(alias.name(), alias.standard());
        }
        for(SnowflakeFunction fn : SnowflakeFunction.values()) {
            SystemFunctionFactory.reg(type(), fn);
        }
    }

    @Override
    public boolean supportCatalog() {
        return true;
    }

    @Override
    public boolean supportSchema() {
        return true;
    }

    /**
     * LIMIT n OFFSET m
     */
    @Override
    public String mergeFinalSelect(DataRuntime runtime, Run run) {
        return pageLimitOffset(runtime, run);
    }

    /**
     * Snowflake 官方自增列 AUTOINCREMENT(默认 START 1 INCREMENT 1)<br/>
     * 原空实现, 自增列被静默建成普通列
     * @param runtime 运行环境主要包含驱动适配器 数据源或客户端
     * @param builder builder
     * @param meta 列
     * @return StringBuilder
     */
    @Override
    public StringBuilder increment(DataRuntime runtime, StringBuilder builder, Column meta) {
        builder.append(" AUTOINCREMENT");
        return builder;
    }
}