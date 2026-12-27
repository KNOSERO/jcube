package com.ravcube.jcube.search.service;

import com.ravcube.jcube.search.document.SearchTestDocument;
import com.ravcube.jcube.search.repository.GenericSearchRepository;
import org.springframework.stereotype.Service;

@Service
public class SearchTestService extends SearchService<SearchTestDocument, String> {
    public SearchTestService(GenericSearchRepository<SearchTestDocument, String> repository) {
        super(repository);
    }
}
