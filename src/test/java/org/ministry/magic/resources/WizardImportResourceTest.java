package org.ministry.magic.resources;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ministry.magic.api.CreateWizardRequest;
import org.ministry.magic.service.WizardService;
import org.xml.sax.SAXParseException;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class WizardImportResourceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void rejectsExternalEntityBeforeRegisteringWizard() throws Exception {
        Path secret = Files.writeString(temporaryDirectory.resolve("secret.txt"), "private-marker");
        String xml = "<!DOCTYPE wizards [<!ENTITY xxe SYSTEM \"" + secret.toUri() + "\">]>"
                     + "<wizards><wizard><firstName>&xxe;</firstName><lastName>Potter</lastName></wizard></wizards>";
        WizardService service = mock(WizardService.class);

        assertThatThrownBy(() -> new WizardImportResource(service).importWizards(xml))
                .isInstanceOf(SAXParseException.class);
        verifyNoInteractions(service);
    }

    @Test
    void importsOrdinaryXml() throws Exception {
        WizardService service = mock(WizardService.class);
        String xml = "<wizards><wizard><firstName>Harry</firstName><lastName>Potter</lastName></wizard></wizards>";

        new WizardImportResource(service).importWizards(xml);

        verify(service).registerWizard(any(CreateWizardRequest.class));
    }
}
