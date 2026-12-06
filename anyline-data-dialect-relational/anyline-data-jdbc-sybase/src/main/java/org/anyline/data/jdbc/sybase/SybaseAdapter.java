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


package org.anyline.data.jdbc.sybase;

import org.anyline.annotation.AnylineComponent;
import org.anyline.data.jdbc.adapter.JDBCAdapter;
import org.anyline.data.jdbc.adapter.init.AbstractJDBCAdapter;
import org.anyline.data.run.Run;
import org.anyline.data.adapter.DriverAdapter.SQL_BUILD_IN_VALUE;
import org.anyline.data.runtime.DataRuntime;
import org.anyline.metadata.Column;
import org.anyline.metadata.type.DatabaseType;

/**
 * Sybase(SAP ASE, T-SQL 同源)<br/>
 * 参考 https://help.sap.com/docs/SAP_ASE<br/>
 * 类型体系与 SQL Server 接近, 分页用 TOP(不支持 LIMIT / OFFSET-FETCH), 标识符用双引号
 */
@AnylineComponent("anyline.data.jdbc.adapter.sybase")
public class SybaseAdapter extends AbstractJDBCAdapter implements JDBCAdapter {
    public DatabaseType type() {
        return DatabaseType.Sybase;
    }

    public SybaseAdapter() {
        super();
        //ASE 标识符引用符
        delimiterFr = "\"";
        delimiterTo = "\"";
        for(SybaseTypeMetadataAlias alias : SybaseTypeMetadataAlias.values()) {
            clear(alias);
        }
        for(SybaseTypeMetadataAlias alias : SybaseTypeMetadataAlias.values()) {
            reg(alias);
            alias(alias.name(), alias.standard());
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
     * ASE 不支持 LIMIT/OFFSET-FETCH, 用 TOP n
     */
    @Override
    public String mergeFinalSelect(DataRuntime runtime, Run run) {
        return pageTop(runtime, run);
    }

    /**
     * ASE 官方标识列 IDENTITY(直接跟在类型后)<br/>
     * 原空实现, 自增列被静默建成普通列
     * @param runtime 运行环境主要包含驱动适配器 数据源或客户端
     * @param builder builder
     * @param meta 列
     * @return StringBuilder
     */
    @Override
    public StringBuilder increment(DataRuntime runtime, StringBuilder builder, Column meta) {
        builder.append(" IDENTITY");
        return builder;
    }

    /**
     * 内置函数<br/>
     * ASE 官方 GETDATE()(原基类返回 null, 时间内置默认值全部缺失)
     * @param runtime 运行环境主要包含驱动适配器 数据源或客户端
     * @param column 列
     * @param value SQL_BUILD_IN_VALUE
     * @return String
     */
    @Override
    public String value(DataRuntime runtime, Column column, SQL_BUILD_IN_VALUE value) {
        if(value == SQL_BUILD_IN_VALUE.CURRENT_DATETIME
                || value == SQL_BUILD_IN_VALUE.CURRENT_TIMESTAMP) {
            return "GETDATE()";
        }
        if(value == SQL_BUILD_IN_VALUE.CURRENT_DATE) {
            return "CURRENT DATE";
        }
        if(value == SQL_BUILD_IN_VALUE.CURRENT_TIME) {
            return "CURRENT TIME";
        }
        return null;
    }
}