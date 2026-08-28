package com.teilenit.teilenit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    //making variable of directional link to website
    private ImageView imageView;
    private androidx.constraintlayout.widget.ConstraintLayout project,note,book;
    private androidx.cardview.widget.CardView c1,c2,c3,c4,c5,c6;
    WebView webview;
    private TextView viewAll;
    private SearchView searchView;
    private ListView mylistView;
    private ArrayList<String> arrayList;
    private ArrayAdapter adapter;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v=inflater.inflate(R.layout.fragment_home, container, false);
        //onclick image open website
        imageView=v.findViewById(R.id.imageView);
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gotoUrl("http://teilenit.000.pe");
            }
        });
        //search bar workable design
        searchView=v.findViewById(R.id.search_bar);
        mylistView=v.findViewById(R.id.listView);
        mylistView.setVisibility(View.GONE);
        arrayList=new ArrayList<>();

        arrayList.add("Html");arrayList.add("Css");arrayList.add("Java Script");arrayList.add("Python");arrayList.add("C language");arrayList.add("Java");arrayList.add("Php");arrayList.add("Sql");
        arrayList.add("Dbms");arrayList.add("Big Data");arrayList.add("Data Visualisation");arrayList.add("Data Analysis");arrayList.add("Data Science");arrayList.add("Cloud Computing");arrayList.add("Computer Vision");
        arrayList.add("Machine Language");arrayList.add("Natural Language Processing");arrayList.add("Cyber Security");arrayList.add("Ethical Hacking");arrayList.add("Web Technology");arrayList.add("Ai");arrayList.add("Computer Graphics");
        arrayList.add("Iot");arrayList.add("Computer Network");
        adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, arrayList);
        mylistView.setAdapter(adapter);

        mylistView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Get the clicked item
                String selectedItem = (String) parent.getItemAtPosition(position);

                // Open a webpage based on the selected item
                openWebPage(selectedItem);
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (TextUtils.isEmpty(newText)) {
                    mylistView.setVisibility(View.GONE);
                } else {
                    mylistView.setVisibility(View.VISIBLE);
                    adapter.getFilter().filter(newText);
                }

                return false;
            }
        });



        //assigning the id to a attribute
        project=v.findViewById(R.id.projects);
        book=v.findViewById(R.id.books);
        note=v.findViewById(R.id.notes);
        //method to of onclick listener for project
        project.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                gotoUrl("http://teilenit.000.pe/resources/projects.php");
                Fragment projects=new RetrieveProjectsFragment();
                FragmentTransaction cont=getActivity().getSupportFragmentManager().beginTransaction();
                cont.replace(R.id.fragment_container,projects,null).addToBackStack(null).commit();
            }

        });

        //method to of onclick listener for books
        book.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fragment books=new RetrieveBooksFragment();
                FragmentTransaction cont=getActivity().getSupportFragmentManager().beginTransaction();
                cont.replace(R.id.fragment_container,books,null).addToBackStack(null).commit();
            }

        });

        //method to of onclick listener for notes
        note.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)  {
//                gotoUrl("http://teilenit.000.pe/resources/notes.php");
                Fragment notes=new RetrieveNotesFragment();
                FragmentTransaction cont=getActivity().getSupportFragmentManager().beginTransaction();
                cont.replace(R.id.fragment_container,notes,null).addToBackStack(null).commit();
            }
        });
        //view all tutorials subjects onclick listener
        viewAll=v.findViewById(R.id.textView11);
        viewAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fragment content=new ContentFragment();
                FragmentTransaction cont=getActivity().getSupportFragmentManager().beginTransaction();
                cont.replace(R.id.fragment_container,content,null).addToBackStack(null).commit();
            }
        });

        c1=v.findViewById(R.id.c1);c2=v.findViewById(R.id.c2);c3=v.findViewById(R.id.c3);c4=v.findViewById(R.id.c4);
        c5=v.findViewById(R.id.c5);c6=v.findViewById(R.id.c6);
        c1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/python.html");}
        });
        c2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/html.html");}
        });
        c3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/ai.html");}
        });
        c4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/Cybersecurity.html");}
        });
        c5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/Data analysis.html");}
        });
        c6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {gotoUrl("http://teilenit.000.pe/tutorial/subject/java.html");}
        });

        return v;
    }

    //its for open searched iteam on array
    private void openWebPage(String selectedItem) {
        // Define URLs for each item (you should replace these with actual URLs)
        String HtmlUrl = "http://teilenit.000.pe/tutorial/subject/html.html";
        String CssUrl = "http://teilenit.000.pe/tutorial/subject/python.html";
        String Java_ScriptUrl = "http://teilenit.000.pe/tutorial/subject/javascript.html";
        String PythonUrl = "http://teilenit.000.pe/tutorial/subject/python.html";
        String C_languageUrl = "http://teilenit.000.pe/tutorial/subject/c.html";
        String JavaUrl = "http://teilenit.000.pe/tutorial/subject/java.html";
        String PhpUrl = "http://teilenit.000.pe/tutorial/subject/php.html";
        String SqlUrl = "http://teilenit.000.pe/tutorial/subject/sql.html";
        String DbmsUrl = "http://teilenit.000.pe/tutorial/subject/dbms.html";
        String Big_DataUrl = "http://teilenit.000.pe/tutorial/subject/big data.html";
        String Data_VisualisationUrl = "http://teilenit.000.pe/tutorial/subject/data visualisation.html";
        String Data_AnalysisUrl = "http://teilenit.000.pe/tutorial/subject/Data analysis.html";
        String Data_ScienceUrl = "http://teilenit.000.pe/tutorial/subject/data science.html";
        String Cloud_ComputingUrl = "http://teilenit.000.pe/tutorial/subject/cloud computing.html";
        String Computer_VisionUrl = "http://teilenit.000.pe/tutorial/subject/computer vision.html";
        String Machine_LanguageUrl = "http://teilenit.000.pe/tutorial/subject/ml.html";
        String Natural_Language_ProcessingUrl = "http://teilenit.000.pe/tutorial/subject/natural language.html";
        String Cyber_SecurityUrl = "http://teilenit.000.pe/tutorial/subject/Cybersecurity.html";
        String Ethical_HackingUrl = "http://teilenit.000.pe/tutorial/subject/ethical hacking.html";
        String Web_TechnologyUrl = "http://teilenit.000.pe/tutorial/subject/web desing.html";
        String AiUrl = "http://teilenit.000.pe/tutorial/subject/ai.html";
        String Computer_GraphicsUrl = "http://teilenit.000.pe/tutorial/subject/Computer Graphics.html";
        String IotUrl = "http://teilenit.000.pe/tutorial/subject/IOT.html";
        String Computer_NetworkUrl = "http://teilenit.000.pe/tutorial/subject/cn.html";
        // Add URLs for other items as needed

        // Open a webpage based on the selected item
        String url;
        switch (selectedItem.toLowerCase()) {
            case "python":
                url = PythonUrl;
                break;
            case "java":
                url = JavaUrl;
                break;
            case "html":
                url = HtmlUrl;
                break;
            case "css":
                url = CssUrl;
                break;
            case "javascript":
                url = Java_ScriptUrl;
                break;
            case "c":
                url = C_languageUrl;
                break;
            case "php":
                url = PhpUrl;
                break;
            case "sql":
                url = SqlUrl;
                break;
            case "dbms":
                url = DbmsUrl;
                break;
            case "big data":
                url = Big_DataUrl;
                break;
            case "data visualisation":
                url = Data_VisualisationUrl;
                break;
            case "data analysis":
                url = Data_AnalysisUrl;
                break;
            case "data science":
                url = Data_ScienceUrl;
                break;
            case "cloud computing":
                url = Cloud_ComputingUrl;
                break;
            case "computer vision":
                url = Computer_VisionUrl;
                break;
            case "machine learning":
                url = Machine_LanguageUrl;
                break;
            case "natural language processing":
                url = Natural_Language_ProcessingUrl;
                break;
            case "cybersecurity":
                url = Cyber_SecurityUrl;
                break;
            case "ethical hacking":
                url = Ethical_HackingUrl;
                break;
            case "web design":
                url = Web_TechnologyUrl;
                break;
            case "ai":
                url = AiUrl;
                break;
            case "computer graphics":
                url = Computer_GraphicsUrl;
                break;
            case "iot":
                url = IotUrl;
                break;
            case "computer network":
                url = Computer_NetworkUrl;
                break;
            default:
                // Default URL or handle other items as needed
                url = "http://teilenit.000.pe";
                break;
        }


        // Open the webpage in a browser
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(browserIntent);
    }
    //its for gotoUrl function which send any string url to a action
    private void gotoUrl(String s) {
        Uri uri=Uri.parse(s);
        startActivity(new Intent(Intent.ACTION_VIEW,uri));
    }
}