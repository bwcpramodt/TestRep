/***** *  Date        | Modified By   | Remarks  *  29/06/2015  | Ajit          | Made Changes for SMIPL */import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.matrixone.apps.domain.DomainRelationship;
import com.matrixone.apps.program.ProjectSpace;
import com.matrixone.apps.domain.util.ContextUtil;
import com.matrixone.apps.domain.util.FrameworkException;
import com.matrixone.apps.domain.util.FrameworkProperties;
import com.matrixone.apps.domain.util.FrameworkUtil;
import com.matrixone.apps.domain.util.MqlUtil;
import com.matrixone.apps.domain.util.PropertyUtil;
import com.matrixone.apps.domain.util.eMatrixDateFormat;
import com.matrixone.apps.common.Person;
import matrix.db.*;

import com.matrixone.apps.domain.DomainObject;
import com.matrixone.apps.domain.DomainConstants;
import matrix.util.StringList;
import com.matrixone.apps.domain.util.MapList;
import msil.enovia.util.MSILConstants;
import msil.enovia.util.MSILRRFQUtil;
import msil.enovia.util.MSILUtil;
import matrix.util.Pattern;
import java.util.*;
import com.matrixone.apps.common.CommonDocument;
import com.matrixone.search.index.impl.IndexerImpl;
import com.matrixone.apps.domain.util.EnoviaResourceBundle;
public class MSILTest_mxJPO extends emxDomainObject_mxJPO
{
    FileWriter fMQL;
    BufferedWriter SCTimeBuffer;

    public MSILTest_mxJPO(Context context, String[] args) throws Exception
    {
        super(context,args);
        fMQL           =  new FileWriter("//enovia/SCTimeAnalysis.xls");
        //fMQL           =  new FileWriter("C:\\SCTimeAnalysis.xls");
        SCTimeBuffer         =  new BufferedWriter(fMQL);
    }
    public int mxMain(Context context, String [] args) throws Exception
    {
        return 12;
    }

    public StringList returnStringList(Object obj) throws Exception
    {
        StringList returnList = new StringList();
        //DomainObject.getAccessRights(con, arg1);


        if(obj instanceof String)
        {
            String strValue = (String)obj;
            returnList = FrameworkUtil.split(strValue,"");
        }
        else if(obj instanceof StringList)
        {
            returnList = (StringList)obj;
        }
        return returnList;
    }
    //FileWriter detailsLog = new FileWriter("C:\\detailsLog.log");
    public void getSCTimeAnalysisReport(Context context, String [] args) throws Exception
    {
        try
        {
            SCTimeBuffer.write("Task Name\tTask Revision\tStart Date\tEnd Date\tRoute Instructions\tObject Type\tObject Name\tProject Name\n");

            /*DomainConstants.MULTI_VALUE_LIST.add("attribute[Route Instructions]");
            DomainConstants.MULTI_VALUE_LIST.add("from[Route Task].to.to[Object Route].from.name");
            DomainConstants.MULTI_VALUE_LIST.add("from[Route Task].to.to[Object Route].from.type");
            DomainConstants.MULTI_VALUE_LIST.add("from[Route Task].to.to[Object Route].from.id");*/
            // rfq
            DomainConstants.MULTI_VALUE_LIST.add("to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[Task Deliverable].from.revision");
            // quotation
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation].from.to[Task Deliverable].from.revision");
            // loc
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");
            // loi
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");

            StringList slObjSelects = new StringList();
            slObjSelects.add("name");
            slObjSelects.add("revision");
            slObjSelects.add("state[Assigned].actual");
            slObjSelects.add("state[Complete].actual");
            slObjSelects.add("attribute[Route Instructions]");
            slObjSelects.add("from[Route Task].to.to[Object Route].from.name");
            slObjSelects.add("from[Route Task].to.to[Object Route].from.type");
            slObjSelects.add("from[Route Task].to.to[Object Route].from.id");         // Commented and Modified by Ajit -- 29/06/2015 -- Made Changes for SMIPL -- Start         
            MapList mlInboxTask = DomainObject.findObjects(context,
                    "Inbox Task",
                    "*",
                    "*",
                    "*",
                    context.getVault().toString(),
                    "current==Complete",
                    false,
                    slObjSelects);
            // Commented and Modified by Ajit -- 29/06/2015 -- Made Changes for SMIPL -- End
            int iMapSize = mlInboxTask.size();
            //detailsLog.write("\niMapSize      ?>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>  "+iMapSize);            detailsLog.flush();

            // RFQ details
            StringList rfqObjSelectList = new StringList();            /* Upgrade For MSIL Migration - START */
//            rfqObjSelectList.addElement("to[RRFQ Package To RFQ]");//
//            rfqObjSelectList.addElement("to[RRFQ To RFQ]");//
//            rfqObjSelectList.addElement("to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");//
//            rfqObjSelectList.addElement("to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");//
//            rfqObjSelectList.addElement("to[Task Deliverable].from.revision");            rfqObjSelectList.add("to[RRFQ Package To RFQ]");            rfqObjSelectList.add("to[RRFQ To RFQ]");            rfqObjSelectList.add("to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");            rfqObjSelectList.add("to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");            rfqObjSelectList.add("to[Task Deliverable].from.revision");            
            // Tool RFQ details
            StringList rfqtObjSelectList = new StringList();
//            rfqObjSelectList.addElement("to[RRFQ Package To Tooling RFQ]");//
//            rfqObjSelectList.addElement("to[RRFQ To Tooling RFQ]");//
//            rfqObjSelectList.addElement("to[RRFQ Package To Tooling RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");//
//            rfqObjSelectList.addElement("to[RRFQ To Tooling RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");//
//            rfqObjSelectList.addElement("to[Task Deliverable].from.revision");            rfqObjSelectList.add("to[RRFQ Package To Tooling RFQ]");            rfqObjSelectList.add("to[RRFQ To Tooling RFQ]");            rfqObjSelectList.add("to[RRFQ Package To Tooling RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");            rfqObjSelectList.add("to[RRFQ To Tooling RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");            rfqObjSelectList.add("to[Task Deliverable].from.revision");
            // Quotation details
            StringList rfqQuotationObjSelectList = new StringList();
//            rfqQuotationObjSelectList.addElement("to[RFQ Quotation].from.to[RRFQ Package To RFQ]");//
//            rfqQuotationObjSelectList.addElement("to[RFQ Quotation].from.to[RRFQ To RFQ]");//
//            rfqQuotationObjSelectList.addElement("to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");//
//            rfqQuotationObjSelectList.addElement("to[RFQ Quotation].from.to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");//
//            rfqQuotationObjSelectList.addElement("to[RFQ Quotation].from.to[Task Deliverable].from.revision");            rfqQuotationObjSelectList.add("to[RFQ Quotation].from.to[RRFQ Package To RFQ]");            rfqQuotationObjSelectList.add("to[RFQ Quotation].from.to[RRFQ To RFQ]");            rfqQuotationObjSelectList.add("to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");            rfqQuotationObjSelectList.add("to[RFQ Quotation].from.to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");            rfqQuotationObjSelectList.add("to[RFQ Quotation].from.to[Task Deliverable].from.revision");
            // LOC details
            StringList locObjSelectList = new StringList();//
//            locObjSelectList.addElement("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ]");//
//            locObjSelectList.addElement("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ]");//
//            locObjSelectList.addElement("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");//
//            locObjSelectList.addElement("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");//
//            locObjSelectList.addElement("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");            locObjSelectList.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ]");            locObjSelectList.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ]");            locObjSelectList.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");            locObjSelectList.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");            locObjSelectList.add("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");
            // LOI details
            StringList loiObjSelectList = new StringList();
//            loiObjSelectList.addElement("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ]");//
//            loiObjSelectList.addElement("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ]");//
//            loiObjSelectList.addElement("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");//
//            loiObjSelectList.addElement("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");//
//            loiObjSelectList.addElement("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");            loiObjSelectList.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ]");            loiObjSelectList.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ]");            loiObjSelectList.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ|to.current!='Cancelled'].to.to[Task Deliverable].from.revision");            loiObjSelectList.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ|from.current!='Cancelled'].from.to[Task Deliverable].from.revision");            loiObjSelectList.add("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");            /* Upgrade For MSIL Migration - END */

            String strProjectName = "";
            for(int i=0; i<iMapSize; i++)
            {
                strProjectName = "";
                boolean bToWrite = false;
                //detailsLog.write("\n...i "+i);                detailsLog.flush();
                Map mpRRFQInfo = (Map)mlInboxTask.get(i);
                //detailsLog.write("\n...mpRRFQInfo......"+mpRRFQInfo);
                String strTaskName  = (String)mpRRFQInfo.get("name");
                //detailsLog.write("\n...strTaskName..."+strTaskName);              detailsLog.flush();
                String strTaskRevision  = (String)mpRRFQInfo.get("revision");
                String strTaskStartDate  = (String)mpRRFQInfo.get("state[Assigned].actual");
                String strTaskEndDate  = (String)mpRRFQInfo.get("state[Complete].actual");
                String strTaskInstructions  = (String)mpRRFQInfo.get("attribute[Route Instructions]");
                //detailsLog.write("\n...slTaskInstructions..."+slTaskInstructions);                detailsLog.flush();
                String strTaskObjectName  = (String)mpRRFQInfo.get("from[Route Task].to.to[Object Route].from.name");
                //detailsLog.write("\n...slTaskObjectName..."+slTaskObjectName);                detailsLog.flush();
                String strTaskObjectType  = (String)mpRRFQInfo.get("from[Route Task].to.to[Object Route].from.type");
                //detailsLog.write("\n...slTaskObjectType..."+slTaskObjectType);                detailsLog.flush();
                String strTaskObjectId  = (String)mpRRFQInfo.get("from[Route Task].to.to[Object Route].from.id");

                if(null != strTaskObjectName && null != strTaskObjectType && null != strTaskObjectId)
                {
                    //for(int nCount = 0; nCount < nListSize; nCount++)
                    {
                        if("RFQ".equalsIgnoreCase(strTaskObjectType))
                        {
                            DomainObject objDO = DomainObject.newInstance(context, strTaskObjectId);

                            // find if RFQ is connected to RRFQ or package or standalone
                            Map rfqDetailMap = objDO.getInfo(context, rfqObjSelectList);
                            StringList slProjectNames = new StringList();
                            if(rfqDetailMap.size() > 0)
                            {
                                String strIsPackage = (String)rfqDetailMap.get("to[RRFQ Package To RFQ]");
                                String strIsRRFQ = (String)rfqDetailMap.get("to[RRFQ To RFQ]");

                                if(null != strIsPackage && !"".equalsIgnoreCase(strIsPackage) && !"null".equalsIgnoreCase(strIsPackage)
                                        && "True".equalsIgnoreCase(strIsPackage) && rfqDetailMap.containsKey("to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqDetailMap.get("to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
                                }
                                else if(null != strIsRRFQ && !"".equalsIgnoreCase(strIsRRFQ) && !"null".equalsIgnoreCase(strIsRRFQ)
                                        && "True".equalsIgnoreCase(strIsRRFQ) && rfqDetailMap.containsKey("to[RRFQ To RFQ].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqDetailMap.get("to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
                                }
                                else if (rfqDetailMap.containsKey("to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqDetailMap.get("to[Task Deliverable].from.revision");
                                }
                                strProjectName = FrameworkUtil.join(slProjectNames, ",");
                            }
                            bToWrite = true;
                            //detailsLog.write("\n..RFQ..strProjectName..."+strProjectName);                            detailsLog.flush();
                        }
                        else if("Tooling RFQ".equalsIgnoreCase(strTaskObjectType))
                        {
                            DomainObject objDO = DomainObject.newInstance(context, strTaskObjectId);

                            // find if RFQ is connected to RRFQ or package or standalone
                            Map rfqDetailMap = objDO.getInfo(context, rfqtObjSelectList);
                            StringList slProjectNames = new StringList();
                            if(rfqDetailMap.size() > 0)
                            {
                                String strIsPackage = (String)rfqDetailMap.get("to[RRFQ Package To Tooling RFQ]");
                                String strIsRRFQ = (String)rfqDetailMap.get("to[RRFQ To Tooling RFQ]");

                                if(null != strIsPackage && !"".equalsIgnoreCase(strIsPackage) && !"null".equalsIgnoreCase(strIsPackage)
                                        && "True".equalsIgnoreCase(strIsPackage) && rfqDetailMap.containsKey("to[RRFQ Package To Tooling RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqDetailMap.get("to[RRFQ Package To RFQ].from.from[RRFQ Package To Tooling RRFQ].to.to[Task Deliverable].from.revision");
                                }
                                else if(null != strIsRRFQ && !"".equalsIgnoreCase(strIsRRFQ) && !"null".equalsIgnoreCase(strIsRRFQ)
                                        && "True".equalsIgnoreCase(strIsRRFQ) && rfqDetailMap.containsKey("to[RRFQ To Tooling RFQ].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqDetailMap.get("to[RRFQ To Tooling RFQ].from.to[Task Deliverable].from.revision");
                                }
                                else if (rfqDetailMap.containsKey("to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqDetailMap.get("to[Task Deliverable].from.revision");
                                }
                                strProjectName = FrameworkUtil.join(slProjectNames, ",");
                            }
                            bToWrite = true;
                            //detailsLog.write("\n..RFQT..strProjectName..."+strProjectName);                           detailsLog.flush();
                        }

                        else if("RFQ Quotation".equalsIgnoreCase(strTaskObjectType))
                        {
                            DomainObject objDO = DomainObject.newInstance(context, strTaskObjectId);

                            // find if quotation is connected to RRFQ or package or standalone
                            Map rfqQuotationDetailMap = objDO.getInfo(context, rfqQuotationObjSelectList);
                            StringList slProjectNames = new StringList();
                            if(rfqQuotationDetailMap.size() > 0)
                            {
                                String strIsPackage = (String)rfqQuotationDetailMap.get("to[RFQ Quotation].from.to[RRFQ Package To RFQ]");
                                String strIsRRFQ = (String)rfqQuotationDetailMap.get("to[RFQ Quotation].from.to[RRFQ To RFQ]");

                                if(null != strIsPackage && !"".equalsIgnoreCase(strIsPackage) && !"null".equalsIgnoreCase(strIsPackage)
                                        && "True".equalsIgnoreCase(strIsPackage) && rfqQuotationDetailMap.containsKey("to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqQuotationDetailMap.get("to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
                                }
                                else if(null != strIsRRFQ && !"".equalsIgnoreCase(strIsRRFQ) && !"null".equalsIgnoreCase(strIsRRFQ)
                                        && "True".equalsIgnoreCase(strIsRRFQ) && rfqQuotationDetailMap.containsKey("to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqQuotationDetailMap.get("to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
                                }
                                else if (rfqQuotationDetailMap.containsKey("to[RFQ Quotation].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)rfqQuotationDetailMap.get("to[RFQ Quotation].from.to[Task Deliverable].from.revision");
                                }
                                strProjectName = FrameworkUtil.join(slProjectNames, ",");
                            //  detailsLog.write("\n..RFQ Quotation..strProjectName..."+strProjectName);                                detailsLog.flush();
                            }
                            bToWrite = true;
                        }
                        else if("LOC".equalsIgnoreCase(strTaskObjectType))
                        {
                            DomainObject objDO = DomainObject.newInstance(context, strTaskObjectId);

                            // find if LOC is connected to RRFQ or package or standalone
                            Map locDetailMap = objDO.getInfo(context, locObjSelectList);
                            StringList slProjectNames = new StringList();
                            if(locDetailMap.size() > 0)
                            {
                                String strIsPackage = (String)locDetailMap.get("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ]");
                                String strIsRRFQ = (String)locDetailMap.get("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ]");

                                if(null != strIsPackage && !"".equalsIgnoreCase(strIsPackage) && !"null".equalsIgnoreCase(strIsPackage)
                                        && "True".equalsIgnoreCase(strIsPackage) && locDetailMap.containsKey("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)locDetailMap.get("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
                                }
                                else if(null != strIsRRFQ && !"".equalsIgnoreCase(strIsRRFQ) && !"null".equalsIgnoreCase(strIsRRFQ)
                                        && "True".equalsIgnoreCase(strIsRRFQ) && locDetailMap.containsKey("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)locDetailMap.get("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
                                }
                                else if (locDetailMap.containsKey("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)locDetailMap.get("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");
                                }
                                strProjectName = FrameworkUtil.join(slProjectNames, ",");

                            //  detailsLog.write("\n..LOC..strProjectName..."+strProjectName);                              detailsLog.flush();
                            }
                            bToWrite = true;
                        }
                        else if("LOI".equalsIgnoreCase(strTaskObjectType))
                        {
                            DomainObject objDO = DomainObject.newInstance(context, strTaskObjectId);

                            // find if LOI is connected to RRFQ or package or standalone
                            Map loiDetailMap = objDO.getInfo(context, loiObjSelectList);
                            StringList slProjectNames = new StringList();
                            if(loiDetailMap.size() > 0)
                            {
                                String strIsPackage = (String)loiDetailMap.get("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ]");
                                String strIsRRFQ = (String)loiDetailMap.get("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ]");

                                if(null != strIsPackage && !"".equalsIgnoreCase(strIsPackage) && !"null".equalsIgnoreCase(strIsPackage)
                                        && "True".equalsIgnoreCase(strIsPackage) && loiDetailMap.containsKey("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)loiDetailMap.get("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
                                }
                                else if(null != strIsRRFQ && !"".equalsIgnoreCase(strIsRRFQ) && !"null".equalsIgnoreCase(strIsRRFQ)
                                        && "True".equalsIgnoreCase(strIsRRFQ) && loiDetailMap.containsKey("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)loiDetailMap.get("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
                                }
                                else if (loiDetailMap.containsKey("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision"))
                                {
                                    slProjectNames = (StringList)loiDetailMap.get("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");
                                }
                                strProjectName = FrameworkUtil.join(slProjectNames, ",");

                            //  detailsLog.write("\n..LOI..strProjectName..."+strProjectName);                              detailsLog.flush();
                            }
                            bToWrite = true;
                        }
                    }
                }
                //detailsLog.write("\n...strProjectName..."+strProjectName);                detailsLog.flush();
                if(bToWrite)
                    SCTimeBuffer.write(strTaskName+"\t"+strTaskRevision+"\t"+strTaskStartDate+"\t"+strTaskEndDate+"\t"+strTaskInstructions+"\t"+strTaskObjectType+"\t"+strTaskObjectName+"\t"+strProjectName+"\n");
            }
            SCTimeBuffer.close();
            // rfq
            DomainConstants.MULTI_VALUE_LIST.remove("to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[Task Deliverable].from.revision");
            // quotation
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation].from.to[Task Deliverable].from.revision");
            // loc
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation To LOC].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");
            // loi
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ Package To RFQ].from.from[RRFQ Package To RRFQ].to.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[RRFQ To RFQ].from.to[Task Deliverable].from.revision");
            DomainConstants.MULTI_VALUE_LIST.remove("to[RFQ Quotation To LOI].from.to[RFQ Quotation].from.to[Task Deliverable].from.revision");
        }
        catch(Exception e)
        {
            
            SCTimeBuffer.close();
        }
    }

    public void CheckChangeTaskBomTest(Context context, String[] args)throws Exception
    {
        fMQL           =  new FileWriter("//enovia/log.log");     // Commented and Modified by Ajit -- 29/06/2015 -- Made Changes for SMIPL -- Start        //ContextUtil.pushContext(context, "Test Everything", "", "eService Production");		//Modified by Tushar on 06/03/2025 for jira 788		String admin_password               =  EnoviaResourceBundle.getProperty(context, "MSIL.Password.AdminPassword");        ContextUtil.pushContext(context, "admin_platform", admin_password, context.getVault().toString());		//Modified by Tushar on 06/03/2025 for jira 788     // Commented and Modified by Ajit -- 29/06/2015 -- Made Changes for SMIPL -- End        String strTriggerOff = MqlUtil.mqlCommand(context, "trigger off", true);
        try{
            String strStartEffectivityDate  =   null;
            SimpleDateFormat sdf            =   new SimpleDateFormat(eMatrixDateFormat.getEMatrixDateFormat(), Locale.US);
            strStartEffectivityDate = sdf.format(new Date());
            String strRelWhere         =   "(attribute["+DomainConstants.ATTRIBUTE_START_EFFECTIVITY_DATE+"] <= \"" + strStartEffectivityDate +"\" && attribute["+DomainConstants.ATTRIBUTE_END_EFFECTIVITY_DATE+"] >= \"" + strStartEffectivityDate +"\")";

            DomainObject doPart                         =   DomainObject.newInstance(context);
            DomainObject doProject                         =   DomainObject.newInstance(context);
            /* Upgrade For MSIL Migration - START */
//            String ATTRIBUTE_COMMON_UN      = PropertyUtil.getSchemaProperty("attribute_MSILCommon_Un");            String ATTRIBUTE_COMMON_UN      = PropertyUtil.getSchemaProperty(context,"attribute_MSILCommon_Un");            /* Upgrade For MSIL Migration - END */

            Calendar cal                    =   Calendar.getInstance();
            cal.add(Calendar.DATE, -6);//-1 for subtracting
            String strEndEffectivityDate    =   sdf.format(cal.getTime());
            
            String strMQLCommand            =   "query connection type 'Task BOM'  where 'Modified>" + "01/31/2015 11:59:59 PM" + "' select id dump";
            fMQL.write("\n....strMQLCommand...."+strMQLCommand);  fMQL.flush();
            MQLCommand mcGetAssign          =   new MQLCommand();
            mcGetAssign.open(context);
            mcGetAssign.executeCommand(context,strMQLCommand);
            String strMQLCommandResult      =   mcGetAssign.getResult();
            mcGetAssign.close(context);
            strMQLCommandResult             =   strMQLCommandResult.replaceAll("Task BOM,",",");
            StringList slIds                =   FrameworkUtil.split(strMQLCommandResult, ",");

            for(int i=0;i<slIds.size();i++)
            {
                Map <Object,Object> map                                 =   new HashMap<>();
                String strSystemValidationRemarks       =   "";
                String strTaskBOM                       =   ((String)slIds.get(i)).trim();
                DomainRelationship domRel               =   new DomainRelationship(strTaskBOM);
                String strLocalKD                       =   domRel.getAttributeValue(context,MSILConstants.ATTR_LOCAL_KD);
                String strRRFQReqd                      =   domRel.getAttributeValue(context,MSILConstants.ATTR_RRFQREQD);
                String strMonitoringReqd                =   domRel.getAttributeValue(context,MSILConstants.ATTR_MONITORINGREQD);
                String strMonitoringReason              =   domRel.getAttributeValue(context,"Monitoring Reqd Reason");
                String strMonitoringRemarks              =  domRel.getAttributeValue(context,"Monitoring Reqd Remarks"); //added by Nitika
                String strENDepartment                  =   domRel.getAttributeValue(context,MSILConstants.ATTR_ENDEPARTMENT);
                String strENPerson                      =   domRel.getAttributeValue(context,MSILConstants.ATTRIBUTE_EN_PERSON_INCHARGE);
                //Commented by Nitika
                //String strSpecMeetingReqd               =   domRel.getAttributeValue(context,"Spec Meeting Required");



                StringList relationshipSelects          =   new StringList(2);
                relationshipSelects.add("torel.attribute["+MSILConstants.ATTR_CLASSIFICATION+"].value");
                relationshipSelects.add("torel.attribute[Modifier].value");
                relationshipSelects.add("torel.to.attribute["+ATTRIBUTE_COMMON_UN+"].value");

                String[] strRelID                       =   new String[1];
                strRelID[0]                             =   strTaskBOM;

                MapList mpValueList                     =   domRel.getInfo(context, strRelID,relationshipSelects);
               fMQL.write("\n....mpValueList...."+mpValueList);  fMQL.flush();
                String strClassificationValue           =   (String)((Map)mpValueList.get(0)).get("torel.attribute["+MSILConstants.ATTR_CLASSIFICATION+"].value");
                String strQuantityValue                 =   (String)((Map)mpValueList.get(0)).get("torel.attribute[Quantity].value");
                String strCommonUnValue                 =   (String)((Map)mpValueList.get(0)).get("torel.to.attribute["+ATTRIBUTE_COMMON_UN+"].value");
                String strModifier                      =   (String)((Map)mpValueList.get(0)).get("torel.attribute[Modifier].value");

                StringList strRelSelect = new StringList(3);
                strRelSelect.add("from.to[Subtask].from.to[Subtask].from.id");
                strRelSelect.add("torel.to.id");
                strRelSelect.add("torel.to.name");

                StringList slobjectSelects = new StringList(1);
                slobjectSelects.add( DomainConstants.SELECT_NAME );

                StringList relSelects=new StringList();
                relSelects.add("id[connection]");

                if(strMonitoringReqd.equals("Yes"))
                {
                    String[] strRel=new String[1];
                    strRel[0]=strTaskBOM;
                    MapList mProjectRevision = domRel.getInfo(context, strRel, strRelSelect);
                    fMQL.write("\n\t....mProjectRevision...."+mProjectRevision);  fMQL.flush();
                    String strProjectID = (String)((Map)mProjectRevision.get(0)).get("from.to[Subtask].from.to[Subtask].from.id");
                    String strpartID = (String)((Map)mProjectRevision.get(0)).get("torel.to.id");
                    String strpartNAME = (String)((Map)mProjectRevision.get(0)).get("torel.to.name");
                    if("48251-61M01-000".equals(strpartNAME))
                    {
                        //
                        fMQL.write("\n\t...strTaskBOM..."+strTaskBOM);  fMQL.flush();
                        //
                        doProject.setId(strProjectID);                        /* Upgrade For MSIL Migration - START */
//                        String strProjectName=doProject.getName(context);                        String strProjectName=doProject.getInfo(context, DomainConstants.SELECT_NAME);                        /* Upgrade For MSIL Migration - END */
                        //
                        doPart.setId(strpartID);
                        String strSpecMeetingReqd               =   doPart.getAttributeValue(context,"Spec Meeting Required"); //added by Nitika                        /* Upgrade For MSIL Migration - START */
//                        MapList mAvailablePart        =   doProject.getRelatedObjects(context,
//                                "Project Part" ,    // Relationship Name Project Vs SMC MOdel
//                                "MSIL Part" ,   // SMC Model Type Name
//                                slobjectSelects ,
//                                relSelects ,
//                                false ,
//                                true ,
//                                (short)0 ,
//                                "name == \"" + strpartNAME + "\"",
//                                strRelWhere) ;                        MapList mAvailablePart        =   doProject.getRelatedObjects(context,                                "Project Part" ,    // Relationship Name Project Vs SMC MOdel                                "MSIL Part" ,   // SMC Model Type Name                                slobjectSelects ,                                relSelects ,                                false ,                                true ,                                (short)0 ,                                "name == \"" + strpartNAME + "\"",                                strRelWhere,                                0) ;                        /* Upgrade For MSIL Migration - END */
                        //
                    }
                }
            }
            ContextUtil.popContext(context);
            String strTriggerOn = MqlUtil.mqlCommand(context, "trigger on", true);
        }

        catch(Exception Ex)
        {
            Ex.printStackTrace();
            ContextUtil.popContext(context);
            String strTriggerOn = MqlUtil.mqlCommand(context, "trigger on", true);
        }
    }
 public void CheckTaskBOMRelSize(Context context, String[] args) throws Exception    {      // FileWriter fw   =  new FileWriter("/data_upload/TaskBomreltest.xls");       //BufferedWriter  bw    =  new BufferedWriter(fw);    try     {              /* Upgrade For MSIL Migration - START *///       String strMQLStmt = "query connection type 'Task BOM' select id dump";//       MQLCommand mqlExecute = new MQLCommand();            //       mqlExecute.open(context);//       //       mqlExecute.executeCommand(context,strMQLStmt);//       String strMQLCommandResult = mqlExecute.getResult();//       //       mqlExecute.close(context);              String strMQLStmt = "query connection type $1 select $2 dump";       String strMQLCommandResult = MqlUtil.mqlCommand(context,strMQLStmt,"Task BOM","id");       /* Upgrade For MSIL Migration - END */             //       HashMap <Object,Object>attributeMap                     =   new HashMap<>();       HashMap <Object,Object>EbomattrMap                     =   new HashMap<>();                   if(null!=strMQLCommandResult && strMQLCommandResult.length()>0)         {            strMQLCommandResult = strMQLCommandResult.replaceAll("Task BOM,",",");                              StringList slTaskBOMRelIds = FrameworkUtil.split(strMQLCommandResult, ",");                              if(null!=slTaskBOMRelIds && slTaskBOMRelIds.size()>0)              {                 int iSLSize = slTaskBOMRelIds.size();              }         }     }     catch (Exception ex)
        {                        ContextUtil.abortTransaction(context);                  ex.printStackTrace();          }} public void getTaskBOMRelAttributesPRD(Context context, String[] args) throws Exception    {       FileWriter fw   =  new FileWriter("/data_upload/TaskBomreltest_new.xls");       BufferedWriter  bw    =  new BufferedWriter(fw);    try     {              /* Upgrade For MSIL Migration - START *///       String strMQLStmt = "query connection type 'Task BOM'  where attribute[MSIL WIP Change]=='FALSE' select id dump";//       MQLCommand mqlExecute = new MQLCommand();            //       mqlExecute.open(context);//       //       mqlExecute.executeCommand(context,strMQLStmt);//       String strMQLCommandResult = mqlExecute.getResult();//       //       mqlExecute.close(context);              String strMQLStmt = "query connection type $1  where attribute[MSIL WIP Change]=='FALSE' select $2 dump";       String strMQLCommandResult = MqlUtil.mqlCommand(context,strMQLStmt,"Task BOM","id");       /* Upgrade For MSIL Migration - END */              //       HashMap <Object,Object>attributeMap                     =   new HashMap<>();       HashMap <Object,Object>EbomattrMap                     =   new HashMap<>();                   if(null!=strMQLCommandResult && strMQLCommandResult.length()>0)         {            strMQLCommandResult = strMQLCommandResult.replaceAll("Task BOM,",",");                              StringList slTaskBOMRelIds = FrameworkUtil.split(strMQLCommandResult, ",");                                           if(null!=slTaskBOMRelIds && slTaskBOMRelIds.size()>0)              {                 int iSLSize = slTaskBOMRelIds.size();                 bw.write(" Task Bom ID \t Owner \t Wip Owner");                                      for(int i=0; i<iSLSize; i++)                  {                     String strTaskBOM                       =   ((String)slTaskBOMRelIds.get(i)).trim();                     String strOwner = "";                     String strRRFQReqd  ="";                     String strWIPOwner="";                     DomainRelationship domRel =    new  DomainRelationship(strTaskBOM);                     strOwner                       =   domRel.getAttributeValue(context,"MSILOwnerCCCode");                     strWIPOwner                      =   domRel.getAttributeValue(context,"MSILWIPOwnerCCCode");                     if(!strOwner.equalsIgnoreCase(strWIPOwner))                      {                                                                   bw.write(" \n "+ strTaskBOM + "\t"+ strOwner + "\t"+strWIPOwner);                      }                                   }                }            }        }   catch(Exception e)        {                                    throw e;        }finally{            bw.close();        }    }public void GetNEWTaskebom(Context context, String[] args) throws Exception    {      FileWriter fw   =  new FileWriter("/enovia/enovadm6/EbomRelAUg24.xls");      BufferedWriter  bw    =  new BufferedWriter(fw);    try     {              /* Upgrade For MSIL Migration - START *///       String strMQLStmt = "query connection type 'EBOM' select id dump";//       MQLCommand mqlExecute = new MQLCommand();            //       mqlExecute.open(context);//       mqlExecute.executeCommand(context,strMQLStmt);//       String strMQLCommandResult = mqlExecute.getResult();//       mqlExecute.close(context);       String strMQLStmt = "query connection type $1 select $2 dump";       String strMQLCommandResult =MqlUtil.mqlCommand(context,strMQLStmt,"EBOM","id");       /* Upgrade For MSIL Migration - END */             if(null!=strMQLCommandResult && strMQLCommandResult.length()>0)         {            strMQLCommandResult = strMQLCommandResult.replaceAll("EBOM,",",");            StringList slEBOMRelIds = FrameworkUtil.split(strMQLCommandResult, ",");            if(null!=slEBOMRelIds && slEBOMRelIds.size()>0)              {                 int iSLSize = slEBOMRelIds.size();                 bw.write(" Ebom ID \t Classification \t Wip Classification");                 for(int i=0; i<iSLSize; i++)                  {                     String strEBOM                       =   ((String)slEBOMRelIds.get(i)).trim();                     DomainRelationship domRel =    new  DomainRelationship(strEBOM);                     String strLocal                       =   domRel.getAttributeValue(context,"Classification");                     String strWIPLocal                       =   domRel.getAttributeValue(context,"WIP Classification");                                         if(!strLocal.equalsIgnoreCase(strWIPLocal))                      {                        bw.write(" \n "+ strEBOM + "\t"+ strLocal + "\t" +strWIPLocal);                       }                                   }                }            }        }   catch(Exception e)        {                                    throw e;        }finally{            bw.close();        }    }}