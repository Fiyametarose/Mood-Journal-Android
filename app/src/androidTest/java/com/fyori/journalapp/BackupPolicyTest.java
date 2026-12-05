package com.fyori.journalapp;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.XmlResourceParser;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class BackupPolicyTest {

    @Test
    public void backupIsDisabledAndRulesExcludeTheDatabase() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ApplicationInfo appInfo = context.getPackageManager()
                .getApplicationInfo(context.getPackageName(), 0);

        assertFalse((appInfo.flags & ApplicationInfo.FLAG_ALLOW_BACKUP) != 0);
        assertTrue(hasDatabaseExclusion(R.xml.backup_rules, null));
        assertTrue(hasDatabaseExclusion(R.xml.data_extraction_rules, "cloud-backup"));
        assertTrue(hasDatabaseExclusion(R.xml.data_extraction_rules, "device-transfer"));
    }

    private boolean hasDatabaseExclusion(int resourceId, String parentTag) throws Exception {
        XmlResourceParser parser = InstrumentationRegistry.getInstrumentation()
                .getTargetContext().getResources().getXml(resourceId);
        String currentParent = null;
        int parentDepth = -1;
        try {
            int event;
            while ((event = parser.next()) != XmlResourceParser.END_DOCUMENT) {
                if (event == XmlResourceParser.START_TAG) {
                    if (parentTag != null && parentTag.equals(parser.getName())) {
                        currentParent = parentTag;
                        parentDepth = parser.getDepth();
                    } else if ("exclude".equals(parser.getName())
                            && (parentTag == null || (parentTag.equals(currentParent)
                            && parser.getDepth() == parentDepth + 1))
                            && "database".equals(parser.getAttributeValue(null, "domain"))
                            && ".".equals(parser.getAttributeValue(null, "path"))) {
                        return true;
                    }
                } else if (event == XmlResourceParser.END_TAG
                        && parentTag != null
                        && parentTag.equals(parser.getName())
                        && parser.getDepth() == parentDepth) {
                    currentParent = null;
                    parentDepth = -1;
                }
            }
            return false;
        } finally {
            parser.close();
        }
    }
}
